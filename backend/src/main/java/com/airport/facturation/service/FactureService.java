package com.airport.facturation.service;

import com.airport.common.crud.CrudService;
import com.airport.common.exception.BusinessRuleException;
import com.airport.common.util.Textes;
import com.airport.facturation.dto.FacturationDto.FactureRequest;
import com.airport.facturation.dto.FacturationDto.FactureResponse;
import com.airport.facturation.entity.AvoirFacture;
import com.airport.facturation.entity.BaremeTarifaire;
import com.airport.facturation.entity.ClientFacturation;
import com.airport.facturation.entity.ContratCommercial;
import com.airport.facturation.entity.Facture;
import com.airport.facturation.entity.LigneFacture;
import com.airport.facturation.entity.PrestationFacturable;
import com.airport.facturation.entity.ReglementFacture;
import com.airport.facturation.repository.AvoirFactureRepository;
import com.airport.facturation.repository.ClientFacturationRepository;
import com.airport.facturation.repository.ContratCommercialRepository;
import com.airport.facturation.repository.FactureRepository;
import com.airport.facturation.repository.LigneFactureRepository;
import com.airport.facturation.repository.PrestationFacturableRepository;
import com.airport.facturation.repository.ReglementFactureRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Invoices. Rules:
 *  - a draft (BROUILLON) can be edited, completed with lines and deleted;
 *  - the totals are recomputed from the lines after every change (recalculer);
 *  - validation needs at least one line and a positive total, gives the number FA-YYYY-NNNNN
 *    and freezes the invoice: no change, no deletion — a correction is a credit note (avoir);
 *  - the paid amount is the SUM of the payments, recomputed (never incremented), so a payment
 *    is never counted twice; the status follows what remains due (statutApresPaiements).
 */
@Service
public class FactureService extends CrudService<Facture, FactureRequest, FactureResponse> {

    static final int DELAI_PAIEMENT_JOURS = 30;

    private final FactureRepository repository;
    private final ClientFacturationRepository clientRepository;
    private final ContratCommercialRepository contratRepository;
    private final LigneFactureRepository ligneRepository;
    private final ReglementFactureRepository reglementRepository;
    private final AvoirFactureRepository avoirRepository;
    private final PrestationFacturableRepository prestationRepository;
    private final Clock clock;

    public FactureService(FactureRepository repository, ClientFacturationRepository clientRepository,
                          ContratCommercialRepository contratRepository, LigneFactureRepository ligneRepository,
                          ReglementFactureRepository reglementRepository, AvoirFactureRepository avoirRepository,
                          PrestationFacturableRepository prestationRepository, Clock clock) {
        this.repository = repository;
        this.clientRepository = clientRepository;
        this.contratRepository = contratRepository;
        this.ligneRepository = ligneRepository;
        this.reglementRepository = reglementRepository;
        this.avoirRepository = avoirRepository;
        this.prestationRepository = prestationRepository;
        this.clock = clock;
    }

    @Override protected JpaRepository<Facture, Long> repository() { return repository; }
    @Override protected String resourceName() { return "Facture"; }
    @Override protected Facture newEntity() { return new Facture(); }
    @Override protected Sort sort() { return Sort.by(Sort.Direction.DESC, "dateEmission", "id"); }

    /** Filters: ?statut=, ?clientId=, ?enRetard=true (due date passed, amount still due). */
    @Override
    protected List<Facture> search(Map<String, String> filters) {
        String statut = filter(filters, "statut");
        Long clientId = filterLong(filters, "clientId");
        boolean enRetard = "true".equals(filter(filters, "enRetard"));
        LocalDate aujourdhui = LocalDate.now(clock);
        return repository.findAll(sort()).stream()
                .filter(f -> statut == null || f.getStatut().name().equals(statut))
                .filter(f -> clientId == null || Objects.equals(f.getClient().getId(), clientId))
                .filter(f -> !enRetard || estEnRetard(f, aujourdhui))
                .toList();
    }

    static boolean estEnRetard(Facture f, LocalDate aujourdhui) {
        return !f.estBrouillon() && f.getStatut() != Facture.Statut.ANNULEE
                && f.resteDu().signum() > 0 && f.getDateEcheance().isBefore(aujourdhui);
    }

    @Override
    protected void apply(FactureRequest request, Facture facture) {
        verifierBrouillon(facture);
        if (request.dateEcheance().isBefore(request.dateEmission())) {
            throw new BusinessRuleException("L'échéance doit être après la date d'émission.");
        }
        ClientFacturation client = trouver(clientRepository, request.clientId(), "Client");
        if (facture.getId() != null && !Objects.equals(facture.getClient().getId(), client.getId())
                && !ligneRepository.findByFactureId(facture.getId()).isEmpty()) {
            throw new BusinessRuleException("Le client ne peut plus changer : la facture a déjà des lignes.");
        }
        ContratCommercial contrat = trouver(contratRepository, request.contratId(), "Contrat");
        if (contrat != null && !Objects.equals(contrat.getClient().getId(), client.getId())) {
            throw new BusinessRuleException("Ce contrat appartient à un autre client.");
        }
        facture.setClient(client);
        facture.setContrat(contrat);
        facture.setDateEmission(request.dateEmission());
        facture.setDateEcheance(request.dateEcheance());
        facture.setCommentaire(Textes.nettoyer(request.commentaire()));
    }

    /** A draft can be deleted; its services become "to invoice" again. A validated invoice never. */
    @Override
    protected void beforeDelete(Facture facture) {
        verifierBrouillon(facture);
        for (PrestationFacturable prestation : prestationRepository.findByFactureId(facture.getId())) {
            prestation.setFacture(null);
            prestation.setStatut(PrestationFacturable.Statut.A_FACTURER);
        }
    }

    /** POST /api/facturation/factures/{id}/validation */
    @Transactional
    public FactureResponse valider(Long id) {
        Facture facture = findEntity(id);
        verifierBrouillon(facture);
        recalculer(facture);
        if (ligneRepository.findByFactureId(id).isEmpty() || facture.getTotalTtc().signum() <= 0) {
            throw new BusinessRuleException("Une facture sans ligne ou à 0 ne peut pas être validée.");
        }
        int annee = facture.getDateEmission().getYear();
        String prefixe = "FA-" + annee + "-";
        facture.setNumero(prefixe + String.format("%05d", repository.countByNumeroStartingWith(prefixe) + 1));
        facture.setStatut(Facture.Statut.VALIDEE);
        facture.setDateValidation(LocalDateTime.now(clock));
        return toResponse(facture);
    }

    /**
     * POST /api/facturation/factures/generation { clientId }:
     * one draft invoice containing every pending service of the customer (one line each).
     */
    @Transactional
    public FactureResponse genererDepuisPrestations(Long clientId) {
        ClientFacturation client = trouver(clientRepository, clientId, "Client");
        List<PrestationFacturable> prestations =
                prestationRepository.findByClientIdAndStatut(clientId, PrestationFacturable.Statut.A_FACTURER);
        if (prestations.isEmpty()) {
            throw new BusinessRuleException("Aucune prestation à facturer pour " + client.getRaisonSociale() + ".");
        }
        Facture facture = nouveauBrouillon(client, "Prestations à facturer");
        for (PrestationFacturable prestation : prestations) {
            BaremeTarifaire bareme = prestation.getBareme();
            String designation = bareme.getLibelle()
                    + (prestation.getVol() != null ? " — vol " + prestation.getVol().getNumeroVol() : "")
                    + " (" + prestation.getDatePrestation() + ")";
            LigneFacture ligne = ajouterLigne(facture, designation, prestation.getQuantite(),
                    bareme.getPrixUnitaire(), bareme.getTauxTva());
            ligne.setBareme(bareme);
            ligne.setPrestation(prestation);
            prestation.setFacture(facture);
            prestation.setStatut(PrestationFacturable.Statut.FACTUREE);
        }
        recalculer(facture);
        return toResponse(facture);
    }

    /** A new draft invoice for a customer (used by the generators of this module). */
    @Transactional
    public Facture nouveauBrouillon(ClientFacturation client, String commentaire) {
        Facture facture = new Facture();
        LocalDate aujourdhui = LocalDate.now(clock);
        facture.setClient(client);
        facture.setDateEmission(aujourdhui);
        facture.setDateEcheance(aujourdhui.plusDays(DELAI_PAIEMENT_JOURS));
        facture.setCommentaire(commentaire);
        return repository.save(facture);
    }

    /** Adds a computed line to a draft (the caller recomputes the totals afterwards). */
    @Transactional
    public LigneFacture ajouterLigne(Facture facture, String designation, BigDecimal quantite,
                                     BigDecimal prixUnitaire, BigDecimal tauxTva) {
        verifierBrouillon(facture);
        LigneFacture ligne = new LigneFacture();
        ligne.setFacture(facture);
        ligne.setDesignation(designation);
        ligne.setQuantite(quantite);
        ligne.setPrixUnitaire(prixUnitaire);
        ligne.setTauxTva(tauxTva);
        BigDecimal[] montants = Montants.ligne(quantite, prixUnitaire, tauxTva);
        ligne.setMontantHt(montants[0]);
        ligne.setMontantTva(montants[1]);
        ligne.setMontantTtc(montants[2]);
        return ligneRepository.save(ligne);
    }

    /** Totals = sums of the lines; paid amount = sum of the payments; credit notes = sum of the avoirs. */
    @Transactional
    public void recalculer(Facture facture) {
        List<LigneFacture> lignes = ligneRepository.findByFactureId(facture.getId());
        facture.setTotalHt(somme(lignes.stream().map(LigneFacture::getMontantHt).toList()));
        facture.setTotalTva(somme(lignes.stream().map(LigneFacture::getMontantTva).toList()));
        facture.setTotalTtc(somme(lignes.stream().map(LigneFacture::getMontantTtc).toList()));
        facture.setMontantRegle(somme(reglementRepository.findByFactureId(facture.getId()).stream()
                .map(ReglementFacture::getMontant).toList()));
        facture.setTotalAvoirs(somme(avoirRepository.findByFactureId(facture.getId()).stream()
                .map(AvoirFacture::getMontantTtc).toList()));
        if (!facture.estBrouillon()) {
            facture.setStatut(statutApresPaiements(facture));
        }
    }

    /** Status of a validated invoice from what remains due. */
    static Facture.Statut statutApresPaiements(Facture f) {
        if (f.resteDu().signum() <= 0) {
            return f.getMontantRegle().signum() == 0 ? Facture.Statut.ANNULEE : Facture.Statut.PAYEE;
        }
        return f.getMontantRegle().signum() > 0 ? Facture.Statut.PAYEE_PARTIELLEMENT : Facture.Statut.VALIDEE;
    }

    static void verifierBrouillon(Facture facture) {
        if (facture.getId() != null && !facture.estBrouillon()) {
            throw new BusinessRuleException("La facture " + facture.getNumero()
                    + " est validée : elle ne peut plus être modifiée. Faites un avoir pour la corriger.");
        }
    }

    private static BigDecimal somme(List<BigDecimal> montants) {
        return Montants.arrondi(montants.stream().reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    @Override
    protected FactureResponse toResponse(Facture entity) {
        return FactureResponse.from(entity);
    }
}
