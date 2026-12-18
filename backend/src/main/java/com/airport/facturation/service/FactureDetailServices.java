package com.airport.facturation.service;

import com.airport.common.crud.CrudService;
import com.airport.common.exception.BusinessRuleException;
import com.airport.common.util.Enums;
import com.airport.common.util.Textes;
import com.airport.facturation.dto.FacturationDto.AvoirRequest;
import com.airport.facturation.dto.FacturationDto.AvoirResponse;
import com.airport.facturation.dto.FacturationDto.LigneRequest;
import com.airport.facturation.dto.FacturationDto.LigneResponse;
import com.airport.facturation.dto.FacturationDto.ReglementRequest;
import com.airport.facturation.dto.FacturationDto.ReglementResponse;
import com.airport.facturation.entity.AvoirFacture;
import com.airport.facturation.entity.BaremeTarifaire;
import com.airport.facturation.entity.Facture;
import com.airport.facturation.entity.LigneFacture;
import com.airport.facturation.entity.ReglementFacture;
import com.airport.facturation.repository.AvoirFactureRepository;
import com.airport.facturation.repository.BaremeTarifaireRepository;
import com.airport.facturation.repository.FactureRepository;
import com.airport.facturation.repository.LigneFactureRepository;
import com.airport.facturation.repository.ReglementFactureRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Lines, payments and credit notes of an invoice. Each change recomputes the invoice. */
public final class FactureDetailServices {

    private FactureDetailServices() {
    }

    /** Filter ?factureId= on the three lists. */
    private static <T> List<T> parFacture(List<T> tous, Map<String, String> filters,
                                          java.util.function.Function<T, Facture> facture) {
        String id = filters == null ? null : filters.get("factureId");
        if (id == null || id.isBlank()) {
            return tous;
        }
        return tous.stream().filter(x -> facture.apply(x).getId().toString().equals(id.trim())).toList();
    }

    /**
     * Invoice lines: only on a draft. When a price-list entry is chosen and the price or the
     * rate is empty, they come from the price list. The amounts are always computed.
     */
    @Service
    public static class LigneFactureService extends CrudService<LigneFacture, LigneRequest, LigneResponse> {

        private final LigneFactureRepository repository;
        private final FactureRepository factureRepository;
        private final BaremeTarifaireRepository baremeRepository;
        private final FactureService factureService;

        public LigneFactureService(LigneFactureRepository repository, FactureRepository factureRepository,
                                   BaremeTarifaireRepository baremeRepository, FactureService factureService) {
            this.repository = repository;
            this.factureRepository = factureRepository;
            this.baremeRepository = baremeRepository;
            this.factureService = factureService;
        }

        @Override protected JpaRepository<LigneFacture, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Ligne de facture"; }
        @Override protected LigneFacture newEntity() { return new LigneFacture(); }

        @Override
        protected List<LigneFacture> search(Map<String, String> filters) {
            return parFacture(repository.findAll(sort()), filters, LigneFacture::getFacture);
        }

        @Override
        protected void apply(LigneRequest request, LigneFacture ligne) {
            Facture facture = trouver(factureRepository, request.factureId(), "Facture");
            FactureService.verifierBrouillon(facture);
            if (ligne.getId() != null && !Objects.equals(ligne.getFacture().getId(), facture.getId())) {
                throw new BusinessRuleException("Une ligne ne change pas de facture.");
            }
            BaremeTarifaire bareme = trouver(baremeRepository, request.baremeId(), "Barème");
            BigDecimal prix = request.prixUnitaire() != null ? request.prixUnitaire()
                    : bareme != null ? bareme.getPrixUnitaire() : null;
            BigDecimal taux = request.tauxTva() != null ? request.tauxTva()
                    : bareme != null ? bareme.getTauxTva() : null;
            if (prix == null || taux == null) {
                throw new BusinessRuleException("Indiquez le prix et la TVA, ou choisissez un barème.");
            }
            BigDecimal[] montants = Montants.ligne(request.quantite(), prix, taux);
            ligne.setFacture(facture);
            ligne.setDesignation(request.designation().trim());
            ligne.setQuantite(request.quantite());
            ligne.setPrixUnitaire(prix);
            ligne.setTauxTva(taux);
            ligne.setMontantHt(montants[0]);
            ligne.setMontantTva(montants[1]);
            ligne.setMontantTtc(montants[2]);
            ligne.setBareme(bareme);
        }

        @Override
        @Transactional
        public LigneResponse create(LigneRequest request) {
            LigneResponse response = super.create(request);
            factureService.recalculer(trouver(factureRepository, request.factureId(), "Facture"));
            return response;
        }

        @Override
        @Transactional
        public LigneResponse update(Long id, LigneRequest request) {
            LigneResponse response = super.update(id, request);
            factureService.recalculer(trouver(factureRepository, request.factureId(), "Facture"));
            return response;
        }

        @Override
        protected void beforeDelete(LigneFacture ligne) {
            FactureService.verifierBrouillon(ligne.getFacture());
            if (ligne.getPrestation() != null) {
                throw new BusinessRuleException(
                        "Cette ligne vient d'une prestation : supprimez le brouillon pour la refacturer.");
            }
        }

        @Override
        @Transactional
        public void delete(Long id) {
            Facture facture = findEntity(id).getFacture();
            super.delete(id);
            factureService.recalculer(facture);
        }

        @Override
        protected LigneResponse toResponse(LigneFacture entity) {
            return LigneResponse.from(entity);
        }
    }

    /**
     * Payments. Rules: only on a validated invoice with an amount due; the amount never exceeds what
     * remains due; the reference is unique (the same bank transfer cannot be entered twice); a payment
     * is never modified nor deleted. The invoice's paid amount is then recomputed as a SUM.
     */
    @Service
    public static class ReglementService extends CrudService<ReglementFacture, ReglementRequest, ReglementResponse> {

        private final ReglementFactureRepository repository;
        private final FactureRepository factureRepository;
        private final FactureService factureService;

        public ReglementService(ReglementFactureRepository repository, FactureRepository factureRepository,
                                FactureService factureService) {
            this.repository = repository;
            this.factureRepository = factureRepository;
            this.factureService = factureService;
        }

        @Override protected JpaRepository<ReglementFacture, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Règlement"; }
        @Override protected ReglementFacture newEntity() { return new ReglementFacture(); }
        @Override protected Sort sort() { return Sort.by(Sort.Direction.DESC, "dateReglement", "id"); }

        @Override
        protected List<ReglementFacture> search(Map<String, String> filters) {
            return parFacture(repository.findAll(sort()), filters, ReglementFacture::getFacture);
        }

        @Override
        protected void apply(ReglementRequest request, ReglementFacture reglement) {
            if (reglement.getId() != null) {
                throw new BusinessRuleException("Un règlement enregistré ne se modifie pas.");
            }
            Facture facture = trouver(factureRepository, request.factureId(), "Facture");
            if (facture.estBrouillon() || facture.getStatut() == Facture.Statut.ANNULEE) {
                throw new BusinessRuleException("Seule une facture validée peut recevoir un règlement.");
            }
            String reference = Textes.majuscules(request.reference());
            if (repository.existsByReference(reference)) {
                throw new BusinessRuleException("Le règlement " + reference + " est déjà enregistré.");
            }
            BigDecimal reste = facture.resteDu();
            if (request.montant().compareTo(reste) > 0) {
                throw new BusinessRuleException("Le montant dépasse le reste dû (" + reste + " DT).");
            }
            reglement.setFacture(facture);
            reglement.setReference(reference);
            reglement.setDateReglement(request.dateReglement());
            reglement.setMontant(Montants.arrondi(request.montant()));
            reglement.setModeReglement(Enums.required(ReglementFacture.Mode.class, request.modeReglement(), "Mode"));
        }

        @Override
        @Transactional
        public ReglementResponse create(ReglementRequest request) {
            ReglementResponse response = super.create(request);
            repository.flush();
            factureService.recalculer(trouver(factureRepository, request.factureId(), "Facture"));
            return response;
        }

        @Override
        protected void beforeDelete(ReglementFacture reglement) {
            throw new BusinessRuleException("Un règlement enregistré ne se supprime pas.");
        }

        @Override
        protected ReglementResponse toResponse(ReglementFacture entity) {
            return ReglementResponse.from(entity);
        }
    }

    /**
     * Credit notes: the only correction of a validated invoice. Their total never exceeds the invoice
     * total minus what was already credited AND paid. Numbered AV-YYYY-NNNNN; never modified.
     */
    @Service
    public static class AvoirService extends CrudService<AvoirFacture, AvoirRequest, AvoirResponse> {

        private final AvoirFactureRepository repository;
        private final FactureRepository factureRepository;
        private final FactureService factureService;
        private final Clock clock;

        public AvoirService(AvoirFactureRepository repository, FactureRepository factureRepository,
                            FactureService factureService, Clock clock) {
            this.repository = repository;
            this.factureRepository = factureRepository;
            this.factureService = factureService;
            this.clock = clock;
        }

        @Override protected JpaRepository<AvoirFacture, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Avoir"; }
        @Override protected AvoirFacture newEntity() { return new AvoirFacture(); }
        @Override protected Sort sort() { return Sort.by(Sort.Direction.DESC, "dateAvoir", "id"); }

        @Override
        protected List<AvoirFacture> search(Map<String, String> filters) {
            return parFacture(repository.findAll(sort()), filters, AvoirFacture::getFacture);
        }

        @Override
        protected void apply(AvoirRequest request, AvoirFacture avoir) {
            if (avoir.getId() != null) {
                throw new BusinessRuleException("Un avoir émis ne se modifie pas.");
            }
            Facture facture = trouver(factureRepository, request.factureId(), "Facture");
            if (facture.estBrouillon()) {
                throw new BusinessRuleException("Un brouillon se corrige directement : l'avoir est pour une facture validée.");
            }
            BigDecimal[] montants = Montants.depuisHt(request.montantHt(), request.tauxTva());
            BigDecimal reste = facture.resteDu();
            if (montants[2].compareTo(reste) > 0) {
                throw new BusinessRuleException("L'avoir (" + montants[2] + " DT TTC) dépasse le montant encore dû ("
                        + reste + " DT).");
            }
            LocalDate date = request.dateAvoir() != null ? request.dateAvoir() : LocalDate.now(clock);
            String prefixe = "AV-" + date.getYear() + "-";
            avoir.setNumero(prefixe + String.format("%05d", repository.countByNumeroStartingWith(prefixe) + 1));
            avoir.setFacture(facture);
            avoir.setDateAvoir(date);
            avoir.setMotif(request.motif().trim());
            avoir.setMontantHt(montants[0]);
            avoir.setTauxTva(request.tauxTva());
            avoir.setMontantTva(montants[1]);
            avoir.setMontantTtc(montants[2]);
        }

        @Override
        @Transactional
        public AvoirResponse create(AvoirRequest request) {
            AvoirResponse response = super.create(request);
            repository.flush();
            factureService.recalculer(trouver(factureRepository, request.factureId(), "Facture"));
            return response;
        }

        @Override
        protected void beforeDelete(AvoirFacture avoir) {
            throw new BusinessRuleException("Un avoir émis ne se supprime pas.");
        }

        @Override
        protected AvoirResponse toResponse(AvoirFacture entity) {
            return AvoirResponse.from(entity);
        }
    }
}
