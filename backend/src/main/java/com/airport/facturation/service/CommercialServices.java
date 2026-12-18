package com.airport.facturation.service;

import com.airport.common.crud.CrudService;
import com.airport.common.exception.BusinessRuleException;
import com.airport.common.util.Enums;
import com.airport.common.util.Textes;
import com.airport.facturation.dto.FacturationDto.BailRequest;
import com.airport.facturation.dto.FacturationDto.BailResponse;
import com.airport.facturation.dto.FacturationDto.BaremeRequest;
import com.airport.facturation.dto.FacturationDto.BaremeResponse;
import com.airport.facturation.dto.FacturationDto.ClientRequest;
import com.airport.facturation.dto.FacturationDto.ClientResponse;
import com.airport.facturation.dto.FacturationDto.ContratRequest;
import com.airport.facturation.dto.FacturationDto.ContratResponse;
import com.airport.facturation.dto.FacturationDto.FactureResponse;
import com.airport.facturation.dto.FacturationDto.LocalRequest;
import com.airport.facturation.dto.FacturationDto.LocalResponse;
import com.airport.facturation.dto.FacturationDto.PrestationRequest;
import com.airport.facturation.dto.FacturationDto.PrestationResponse;
import com.airport.facturation.dto.FacturationDto.RapportRequest;
import com.airport.facturation.dto.FacturationDto.RapportResponse;
import com.airport.facturation.entity.BailCommercial;
import com.airport.facturation.entity.BaremeTarifaire;
import com.airport.facturation.entity.ClientFacturation;
import com.airport.facturation.entity.ContratCommercial;
import com.airport.facturation.entity.Facture;
import com.airport.facturation.entity.LocalCommercial;
import com.airport.facturation.entity.PrestationFacturable;
import com.airport.facturation.entity.RapportVentesLocataire;
import com.airport.facturation.repository.BailCommercialRepository;
import com.airport.facturation.repository.BaremeTarifaireRepository;
import com.airport.facturation.repository.ClientFacturationRepository;
import com.airport.facturation.repository.ContratCommercialRepository;
import com.airport.facturation.repository.LocalCommercialRepository;
import com.airport.facturation.repository.PrestationFacturableRepository;
import com.airport.facturation.repository.RapportVentesLocataireRepository;
import com.airport.operations.repository.CompagnieAerienneRepository;
import com.airport.operations.repository.TerminalRepository;
import com.airport.operations.repository.VolRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Commercial units, customers, price list, contracts, leases, billable services, tenant sales. */
public final class CommercialServices {

    private CommercialServices() {
    }

    @Service
    public static class LocalService extends CrudService<LocalCommercial, LocalRequest, LocalResponse> {
        private final LocalCommercialRepository repository;
        private final TerminalRepository terminalRepository;

        public LocalService(LocalCommercialRepository repository, TerminalRepository terminalRepository) {
            this.repository = repository;
            this.terminalRepository = terminalRepository;
        }

        @Override protected JpaRepository<LocalCommercial, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Local commercial"; }
        @Override protected LocalCommercial newEntity() { return new LocalCommercial(); }
        @Override protected Sort sort() { return Sort.by("code"); }

        @Override
        protected void apply(LocalRequest request, LocalCommercial entity) {
            entity.setCode(Textes.majuscules(request.code()));
            entity.setDesignation(request.designation().trim());
            entity.setTerminal(trouver(terminalRepository, request.terminalId(), "Terminal"));
            entity.setTypeLocal(Enums.required(LocalCommercial.Type.class, request.typeLocal(), "Type de local"));
            entity.setSurfaceM2(request.surfaceM2());
            LocalCommercial.Statut statut = Enums.parse(LocalCommercial.Statut.class, request.statut(), "Statut");
            entity.setStatut(statut != null ? statut : LocalCommercial.Statut.LIBRE);
        }

        @Override
        protected LocalResponse toResponse(LocalCommercial entity) {
            return LocalResponse.from(entity);
        }
    }

    @Service
    public static class ClientService extends CrudService<ClientFacturation, ClientRequest, ClientResponse> {
        private final ClientFacturationRepository repository;
        private final CompagnieAerienneRepository compagnieRepository;

        public ClientService(ClientFacturationRepository repository, CompagnieAerienneRepository compagnieRepository) {
            this.repository = repository;
            this.compagnieRepository = compagnieRepository;
        }

        @Override protected JpaRepository<ClientFacturation, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Client"; }
        @Override protected ClientFacturation newEntity() { return new ClientFacturation(); }
        @Override protected Sort sort() { return Sort.by("raisonSociale"); }

        @Override
        protected void apply(ClientRequest request, ClientFacturation entity) {
            entity.setCode(Textes.majuscules(request.code()));
            entity.setRaisonSociale(request.raisonSociale().trim());
            entity.setTypeClient(Enums.required(ClientFacturation.Type.class, request.typeClient(), "Type de client"));
            entity.setMatriculeFiscal(Textes.majuscules(request.matriculeFiscal()));
            entity.setEmail(Textes.nettoyer(request.email()));
            entity.setTelephone(Textes.nettoyer(request.telephone()));
            entity.setAdresse(Textes.nettoyer(request.adresse()));
            entity.setCompagnie(trouver(compagnieRepository, request.compagnieId(), "Compagnie"));
            entity.setActif(request.actif() == null || request.actif());
        }

        @Override
        protected ClientResponse toResponse(ClientFacturation entity) {
            return ClientResponse.from(entity);
        }
    }

    @Service
    public static class BaremeService extends CrudService<BaremeTarifaire, BaremeRequest, BaremeResponse> {
        private final BaremeTarifaireRepository repository;

        public BaremeService(BaremeTarifaireRepository repository) {
            this.repository = repository;
        }

        @Override protected JpaRepository<BaremeTarifaire, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Barème"; }
        @Override protected BaremeTarifaire newEntity() { return new BaremeTarifaire(); }
        @Override protected Sort sort() { return Sort.by("code"); }

        @Override
        protected void apply(BaremeRequest request, BaremeTarifaire entity) {
            entity.setCode(Textes.majuscules(request.code()));
            entity.setLibelle(request.libelle().trim());
            entity.setCategorie(Enums.required(BaremeTarifaire.Categorie.class, request.categorie(), "Catégorie"));
            entity.setUnite(Enums.required(BaremeTarifaire.Unite.class, request.unite(), "Unité"));
            entity.setPrixUnitaire(request.prixUnitaire());
            entity.setTauxTva(request.tauxTva());
            entity.setActif(request.actif() == null || request.actif());
        }

        @Override
        protected BaremeResponse toResponse(BaremeTarifaire entity) {
            return BaremeResponse.from(entity);
        }
    }

    @Service
    public static class ContratService extends CrudService<ContratCommercial, ContratRequest, ContratResponse> {
        private final ContratCommercialRepository repository;
        private final ClientFacturationRepository clientRepository;

        public ContratService(ContratCommercialRepository repository, ClientFacturationRepository clientRepository) {
            this.repository = repository;
            this.clientRepository = clientRepository;
        }

        @Override protected JpaRepository<ContratCommercial, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Contrat"; }
        @Override protected ContratCommercial newEntity() { return new ContratCommercial(); }
        @Override protected Sort sort() { return Sort.by(Sort.Direction.DESC, "dateDebut"); }

        @Override
        protected void apply(ContratRequest request, ContratCommercial entity) {
            if (request.dateFin() != null && request.dateFin().isBefore(request.dateDebut())) {
                throw new BusinessRuleException("La fin du contrat est avant son début.");
            }
            entity.setReference(Textes.majuscules(request.reference()));
            entity.setClient(trouver(clientRepository, request.clientId(), "Client"));
            entity.setObjet(request.objet().trim());
            entity.setDateDebut(request.dateDebut());
            entity.setDateFin(request.dateFin());
            entity.setMontantMensuel(request.montantMensuel());
            ContratCommercial.Statut statut = Enums.parse(ContratCommercial.Statut.class, request.statut(), "Statut");
            entity.setStatut(statut != null ? statut : ContratCommercial.Statut.BROUILLON);
            entity.setConditions(Textes.nettoyer(request.conditions()));
        }

        @Override
        protected ContratResponse toResponse(ContratCommercial entity) {
            return ContratResponse.from(entity);
        }
    }

    /** Leases. A unit is never leased twice on overlapping periods; the lease stays inside its contract. */
    @Service
    public static class BailService extends CrudService<BailCommercial, BailRequest, BailResponse> {
        private final BailCommercialRepository repository;
        private final ContratCommercialRepository contratRepository;
        private final LocalCommercialRepository localRepository;

        public BailService(BailCommercialRepository repository, ContratCommercialRepository contratRepository,
                           LocalCommercialRepository localRepository) {
            this.repository = repository;
            this.contratRepository = contratRepository;
            this.localRepository = localRepository;
        }

        @Override protected JpaRepository<BailCommercial, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Bail"; }
        @Override protected BailCommercial newEntity() { return new BailCommercial(); }
        @Override protected Sort sort() { return Sort.by(Sort.Direction.DESC, "dateDebut"); }

        @Override
        protected void apply(BailRequest request, BailCommercial bail) {
            if (!request.dateFin().isAfter(request.dateDebut())) {
                throw new BusinessRuleException("La fin du bail doit être après son début.");
            }
            ContratCommercial contrat = trouver(contratRepository, request.contratId(), "Contrat");
            LocalCommercial local = trouver(localRepository, request.localId(), "Local");
            if (request.dateDebut().isBefore(contrat.getDateDebut())
                    || (contrat.getDateFin() != null && request.dateFin().isAfter(contrat.getDateFin()))) {
                throw new BusinessRuleException("Le bail doit rester dans la période du contrat.");
            }
            boolean chevauche = repository.findByLocalId(local.getId()).stream()
                    .filter(b -> !Objects.equals(b.getId(), bail.getId()))
                    .anyMatch(b -> b.getDateDebut().isBefore(request.dateFin())
                            && request.dateDebut().isBefore(b.getDateFin()));
            if (chevauche) {
                throw new BusinessRuleException("Le local " + local.getCode() + " est déjà loué sur cette période.");
            }
            bail.setContrat(contrat);
            bail.setLocal(local);
            bail.setDateDebut(request.dateDebut());
            bail.setDateFin(request.dateFin());
            bail.setLoyerMensuel(request.loyerMensuel());
            bail.setChargesMensuelles(valeur(request.chargesMensuelles()));
            bail.setPourcentageCa(valeur(request.pourcentageCa()));
            bail.setDepotGarantie(valeur(request.depotGarantie()));
            local.setStatut(LocalCommercial.Statut.LOUE);
        }

        @Override
        protected BailResponse toResponse(BailCommercial entity) {
            return BailResponse.from(entity);
        }
    }

    /** Services to invoice. Only a service not yet invoiced can be modified or deleted. Filters: ?statut, ?clientId. */
    @Service
    public static class PrestationService
            extends CrudService<PrestationFacturable, PrestationRequest, PrestationResponse> {
        private final PrestationFacturableRepository repository;
        private final ClientFacturationRepository clientRepository;
        private final BaremeTarifaireRepository baremeRepository;
        private final VolRepository volRepository;

        public PrestationService(PrestationFacturableRepository repository,
                                 ClientFacturationRepository clientRepository,
                                 BaremeTarifaireRepository baremeRepository, VolRepository volRepository) {
            this.repository = repository;
            this.clientRepository = clientRepository;
            this.baremeRepository = baremeRepository;
            this.volRepository = volRepository;
        }

        @Override protected JpaRepository<PrestationFacturable, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Prestation"; }
        @Override protected PrestationFacturable newEntity() { return new PrestationFacturable(); }
        @Override protected Sort sort() { return Sort.by(Sort.Direction.DESC, "datePrestation"); }

        @Override
        protected List<PrestationFacturable> search(Map<String, String> filters) {
            String statut = filter(filters, "statut");
            Long clientId = filterLong(filters, "clientId");
            return repository.findAll(sort()).stream()
                    .filter(p -> statut == null || p.getStatut().name().equals(statut))
                    .filter(p -> clientId == null || Objects.equals(p.getClient().getId(), clientId))
                    .toList();
        }

        @Override
        protected void apply(PrestationRequest request, PrestationFacturable prestation) {
            verifierNonFacturee(prestation);
            BaremeTarifaire bareme = trouver(baremeRepository, request.baremeId(), "Barème");
            if (!Boolean.TRUE.equals(bareme.getActif())) {
                throw new BusinessRuleException("Le barème " + bareme.getCode() + " n'est plus utilisé.");
            }
            prestation.setClient(trouver(clientRepository, request.clientId(), "Client"));
            prestation.setBareme(bareme);
            prestation.setVol(trouver(volRepository, request.volId(), "Vol"));
            prestation.setDatePrestation(request.datePrestation());
            prestation.setQuantite(request.quantite());
            prestation.setDescription(Textes.nettoyer(request.description()));
        }

        @Override
        protected void beforeDelete(PrestationFacturable prestation) {
            verifierNonFacturee(prestation);
        }

        private static void verifierNonFacturee(PrestationFacturable prestation) {
            if (prestation.getStatut() == PrestationFacturable.Statut.FACTUREE) {
                throw new BusinessRuleException("Cette prestation est déjà facturée.");
            }
        }

        @Override
        protected PrestationResponse toResponse(PrestationFacturable entity) {
            return PrestationResponse.from(entity);
        }
    }

    /**
     * Monthly sales of tenants. One report per lease and month; variable rent = turnover x lease percentage.
     * Action "facturer": a draft invoice with the variable rent; the report cannot change afterwards.
     */
    @Service
    public static class RapportVentesService
            extends CrudService<RapportVentesLocataire, RapportRequest, RapportResponse> {
        private final RapportVentesLocataireRepository repository;
        private final BailCommercialRepository bailRepository;
        private final FactureService factureService;
        private final Clock clock;

        public RapportVentesService(RapportVentesLocataireRepository repository, BailCommercialRepository bailRepository,
                                    FactureService factureService, Clock clock) {
            this.repository = repository;
            this.bailRepository = bailRepository;
            this.factureService = factureService;
            this.clock = clock;
        }

        @Override protected JpaRepository<RapportVentesLocataire, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Rapport de ventes"; }
        @Override protected RapportVentesLocataire newEntity() { return new RapportVentesLocataire(); }
        @Override protected Sort sort() { return Sort.by(Sort.Direction.DESC, "periode"); }

        @Override
        protected void apply(RapportRequest request, RapportVentesLocataire rapport) {
            if (rapport.getFacture() != null) {
                throw new BusinessRuleException("Ce rapport est déjà facturé : il ne peut plus changer.");
            }
            BailCommercial bail = trouver(bailRepository, request.bailId(), "Bail");
            LocalDate periode = request.periode().withDayOfMonth(1);
            if (periode.isBefore(bail.getDateDebut().withDayOfMonth(1)) || periode.isAfter(bail.getDateFin())) {
                throw new BusinessRuleException("Ce mois n'est pas couvert par le bail.");
            }
            boolean memePeriode = rapport.getId() != null && Objects.equals(rapport.getBail().getId(), bail.getId())
                    && rapport.getPeriode().equals(periode);
            if (!memePeriode && repository.existsByBailIdAndPeriode(bail.getId(), periode)) {
                throw new BusinessRuleException("Les ventes de ce mois sont déjà déclarées pour ce bail.");
            }
            rapport.setBail(bail);
            rapport.setPeriode(periode);
            rapport.setChiffreAffaires(request.chiffreAffaires());
            rapport.setRedevanceCalculee(request.chiffreAffaires().multiply(bail.getPourcentageCa())
                    .divide(BigDecimal.valueOf(100), Montants.ECHELLE, RoundingMode.HALF_UP));
            rapport.setDateDeclaration(request.dateDeclaration() != null ? request.dateDeclaration()
                    : LocalDate.now(clock));
        }

        /** POST /api/facturation/rapports-ventes/{id}/facturation */
        @Transactional
        public FactureResponse facturer(Long id) {
            RapportVentesLocataire rapport = findEntity(id);
            if (rapport.getFacture() != null) {
                throw new BusinessRuleException("Ce rapport est déjà facturé.");
            }
            if (rapport.getRedevanceCalculee().signum() <= 0) {
                throw new BusinessRuleException("La redevance de ce mois est nulle : rien à facturer.");
            }
            BailCommercial bail = rapport.getBail();
            ClientFacturation client = bail.getContrat().getClient();
            Facture facture = factureService.nouveauBrouillon(client, "Redevance variable " + rapport.getPeriode());
            facture.setContrat(bail.getContrat());
            factureService.ajouterLigne(facture, "Redevance " + bail.getPourcentageCa() + " % du CA — local "
                            + bail.getLocal().getCode() + " — " + rapport.getPeriode().getMonthValue() + "/"
                            + rapport.getPeriode().getYear(), BigDecimal.ONE, rapport.getRedevanceCalculee(),
                    BigDecimal.valueOf(19));
            factureService.recalculer(facture);
            rapport.setFacture(facture);
            return FactureResponse.from(facture);
        }

        @Override
        protected void beforeDelete(RapportVentesLocataire rapport) {
            if (rapport.getFacture() != null) {
                throw new BusinessRuleException("Ce rapport est déjà facturé.");
            }
        }

        @Override
        protected RapportResponse toResponse(RapportVentesLocataire entity) {
            return RapportResponse.from(entity);
        }
    }

    private static BigDecimal valeur(BigDecimal montant) {
        return montant != null ? montant : BigDecimal.ZERO;
    }
}
