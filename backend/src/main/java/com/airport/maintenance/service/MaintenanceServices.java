package com.airport.maintenance.service;

import com.airport.common.crud.ChangementStatutRequest;
import com.airport.common.crud.CrudService;
import com.airport.common.exception.BusinessRuleException;
import com.airport.common.exception.ResourceNotFoundException;
import com.airport.common.util.Enums;
import com.airport.common.util.Textes;
import com.airport.maintenance.dto.MaintenanceDto.EquipementRequest;
import com.airport.maintenance.dto.MaintenanceDto.EquipementResponse;
import com.airport.maintenance.dto.MaintenanceDto.InterventionRequest;
import com.airport.maintenance.dto.MaintenanceDto.InterventionResponse;
import com.airport.maintenance.dto.MaintenanceDto.OrdreRequest;
import com.airport.maintenance.dto.MaintenanceDto.OrdreResponse;
import com.airport.maintenance.dto.MaintenanceDto.PieceRequest;
import com.airport.maintenance.dto.MaintenanceDto.PieceResponse;
import com.airport.maintenance.dto.MaintenanceDto.PlanRequest;
import com.airport.maintenance.dto.MaintenanceDto.PlanResponse;
import com.airport.maintenance.entity.Equipement;
import com.airport.maintenance.entity.Incident;
import com.airport.maintenance.entity.Intervention;
import com.airport.maintenance.entity.OrdreTravail;
import com.airport.maintenance.entity.PieceIntervention;
import com.airport.maintenance.entity.PlanMaintenance;
import com.airport.maintenance.repository.EquipementRepository;
import com.airport.maintenance.repository.IncidentRepository;
import com.airport.maintenance.repository.InterventionRepository;
import com.airport.maintenance.repository.OrdreTravailRepository;
import com.airport.maintenance.repository.PieceInterventionRepository;
import com.airport.maintenance.repository.PlanMaintenanceRepository;
import com.airport.operations.repository.TerminalRepository;
import com.airport.rh.entity.Employe;
import com.airport.rh.repository.EmployeRepository;
import com.airport.stocks.entity.ArticleStock;
import com.airport.stocks.entity.Entrepot;
import com.airport.stocks.entity.MouvementStock;
import com.airport.stocks.repository.ArticleStockRepository;
import com.airport.stocks.repository.EntrepotRepository;
import com.airport.stocks.service.MouvementStockService;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Equipment inventory, preventive plans, work orders, interventions and spare parts. */
public final class MaintenanceServices {

    /** Preventive orders are generated for the plans due within this many days. */
    static final int HORIZON_GENERATION_JOURS = 7;

    private MaintenanceServices() {
    }

    static Employe technicienActif(EmployeRepository repository, Long id) {
        if (id == null) {
            return null;
        }
        Employe technicien = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Technicien", id));
        if (technicien.getStatut() != Employe.Statut.ACTIF) {
            throw new BusinessRuleException(technicien.nomComplet() + " n'est pas actif.");
        }
        return technicien;
    }

    /**
     * Equipment. Code unique; it cannot be put back EN_SERVICE by hand while a work order is in progress;
     * it is not deleted once it has work orders or incidents (put it HORS_SERVICE).
     */
    @Service
    public static class EquipementService extends CrudService<Equipement, EquipementRequest, EquipementResponse> {
        private final EquipementRepository repository;
        private final TerminalRepository terminalRepository;
        private final OrdreTravailRepository ordreRepository;
        private final IncidentRepository incidentRepository;

        public EquipementService(EquipementRepository repository, TerminalRepository terminalRepository,
                                 OrdreTravailRepository ordreRepository, IncidentRepository incidentRepository) {
            this.repository = repository;
            this.terminalRepository = terminalRepository;
            this.ordreRepository = ordreRepository;
            this.incidentRepository = incidentRepository;
        }

        @Override protected JpaRepository<Equipement, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Équipement"; }
        @Override protected Equipement newEntity() { return new Equipement(); }
        @Override protected Sort sort() { return Sort.by("code"); }

        /** Filters: ?statut=, ?typeEquipement=, ?terminalId=, ?horsService=true (EN_PANNE or HORS_SERVICE). */
        @Override
        protected List<Equipement> search(Map<String, String> filters) {
            String statut = filter(filters, "statut");
            String type = filter(filters, "typeEquipement");
            Long terminalId = filterLong(filters, "terminalId");
            boolean horsService = "true".equals(filter(filters, "horsService"));
            return repository.findAll(sort()).stream()
                    .filter(e -> statut == null || e.getStatut().name().equals(statut))
                    .filter(e -> type == null || e.getTypeEquipement().name().equals(type))
                    .filter(e -> terminalId == null || (e.getTerminal() != null
                            && Objects.equals(e.getTerminal().getId(), terminalId)))
                    .filter(e -> !horsService || e.getStatut() == Equipement.Statut.EN_PANNE
                            || e.getStatut() == Equipement.Statut.HORS_SERVICE)
                    .toList();
        }

        @Override
        protected void apply(EquipementRequest request, Equipement equipement) {
            String code = Textes.majuscules(request.code());
            repository.findByCode(code)
                    .filter(autre -> !Objects.equals(autre.getId(), equipement.getId()))
                    .ifPresent(autre -> {
                        throw new BusinessRuleException("Un équipement a déjà le code " + code + ".");
                    });
            Equipement.Statut statut = Enums.parse(Equipement.Statut.class, request.statut(), "Statut");
            statut = statut != null ? statut : (equipement.getId() == null ? Equipement.Statut.EN_SERVICE
                    : equipement.getStatut());
            if (equipement.getId() != null && statut == Equipement.Statut.EN_SERVICE
                    && equipement.getStatut() != Equipement.Statut.EN_SERVICE
                    && ordreRepository.findByEquipementId(equipement.getId()).stream()
                            .anyMatch(o -> o.getStatut() == OrdreTravail.Statut.EN_COURS)) {
                throw new BusinessRuleException("Un ordre de travail est en cours : terminez-le pour remettre "
                        + "l'équipement en service.");
            }
            equipement.setCode(code);
            equipement.setNom(request.nom().trim());
            equipement.setTypeEquipement(Enums.required(Equipement.Type.class, request.typeEquipement(), "Type"));
            equipement.setTerminal(trouver(terminalRepository, request.terminalId(), "Terminal"));
            equipement.setLocalisation(Textes.nettoyer(request.localisation()));
            equipement.setNumeroSerie(Textes.nettoyer(request.numeroSerie()));
            equipement.setFabricant(Textes.nettoyer(request.fabricant()));
            equipement.setDateMiseService(request.dateMiseService());
            equipement.setCriticite(Enums.required(Equipement.Criticite.class, request.criticite(), "Criticité"));
            equipement.setStatut(statut);
        }

        @Override
        protected void beforeDelete(Equipement equipement) {
            boolean utilise = !ordreRepository.findByEquipementId(equipement.getId()).isEmpty()
                    || incidentRepository.findAll().stream().anyMatch(i -> i.getEquipement() != null
                            && Objects.equals(i.getEquipement().getId(), equipement.getId()));
            if (utilise) {
                throw new BusinessRuleException("Cet équipement a un historique : mettez-le hors service.");
            }
        }

        @Override
        protected EquipementResponse toResponse(Equipement entity) {
            return EquipementResponse.from(entity);
        }
    }

    /**
     * Preventive plans. Next due date = last execution (or today) + frequency when not given.
     * POST /plans/generation creates the preventive orders of the plans due within 7 days (once per plan).
     */
    @Service
    public static class PlanService extends CrudService<PlanMaintenance, PlanRequest, PlanResponse> {
        private final PlanMaintenanceRepository repository;
        private final EquipementRepository equipementRepository;
        private final OrdreTravailRepository ordreRepository;
        private final OrdreService ordreService;
        private final Clock clock;

        public PlanService(PlanMaintenanceRepository repository, EquipementRepository equipementRepository,
                           OrdreTravailRepository ordreRepository, OrdreService ordreService, Clock clock) {
            this.repository = repository;
            this.equipementRepository = equipementRepository;
            this.ordreRepository = ordreRepository;
            this.ordreService = ordreService;
            this.clock = clock;
        }

        @Override protected JpaRepository<PlanMaintenance, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Plan de maintenance"; }
        @Override protected PlanMaintenance newEntity() { return new PlanMaintenance(); }
        @Override protected Sort sort() { return Sort.by("prochaineEcheance"); }

        /** Filters: ?equipementId=, ?enRetard=true. */
        @Override
        protected List<PlanMaintenance> search(Map<String, String> filters) {
            Long equipementId = filterLong(filters, "equipementId");
            boolean enRetard = "true".equals(filter(filters, "enRetard"));
            LocalDate aujourdhui = LocalDate.now(clock);
            return repository.findAll(sort()).stream()
                    .filter(p -> equipementId == null || Objects.equals(p.getEquipement().getId(), equipementId))
                    .filter(p -> !enRetard || (p.isActif() && p.getProchaineEcheance().isBefore(aujourdhui)))
                    .toList();
        }

        @Override
        protected void apply(PlanRequest request, PlanMaintenance plan) {
            LocalDate aujourdhui = LocalDate.now(clock);
            if (request.derniereExecution() != null && request.derniereExecution().isAfter(aujourdhui)) {
                throw new BusinessRuleException("La dernière exécution ne peut pas être dans le futur.");
            }
            plan.setEquipement(trouver(equipementRepository, request.equipementId(), "Équipement"));
            plan.setLibelle(request.libelle().trim());
            plan.setFrequenceJours(request.frequenceJours());
            plan.setDureeEstimeeHeures(request.dureeEstimeeHeures());
            plan.setDerniereExecution(request.derniereExecution());
            LocalDate base = request.derniereExecution() != null ? request.derniereExecution() : aujourdhui;
            plan.setProchaineEcheance(request.prochaineEcheance() != null ? request.prochaineEcheance()
                    : base.plusDays(request.frequenceJours()));
            plan.setActif(request.actif() == null || request.actif());
        }

        @Transactional
        public List<OrdreResponse> generer() {
            LocalDate limite = LocalDate.now(clock).plusDays(HORIZON_GENERATION_JOURS);
            List<OrdreResponse> crees = new ArrayList<>();
            for (PlanMaintenance plan : repository.findAll(sort())) {
                boolean dejaOuvert = ordreRepository.findByPlanId(plan.getId()).stream().anyMatch(OrdreTravail::estOuvert);
                if (plan.isActif() && !plan.getProchaineEcheance().isAfter(limite) && !dejaOuvert) {
                    boolean enRetard = plan.getProchaineEcheance().isBefore(LocalDate.now(clock));
                    crees.add(ordreService.create(new OrdreRequest(plan.getEquipement().getId(), null, plan.getId(),
                            "PREVENTIF", enRetard ? "HAUTE" : "NORMALE", plan.getLibelle(), null,
                            plan.getProchaineEcheance())));
                }
            }
            return crees;
        }

        @Override
        protected void beforeDelete(PlanMaintenance plan) {
            if (!ordreRepository.findByPlanId(plan.getId()).isEmpty()) {
                throw new BusinessRuleException("Ce plan a déjà des ordres de travail : désactivez-le.");
            }
        }

        @Override
        protected PlanResponse toResponse(PlanMaintenance entity) {
            return PlanResponse.from(entity, LocalDate.now(clock));
        }
    }

    /**
     * Work orders. Rules:
     *  - number OT-YYYY-NNNNN; a preventive order has a plan of the same equipment; the incident of a
     *    corrective order is still open and concerns the same equipment (when it names one);
     *  - status OUVERT -> PLANIFIE (technician and date needed) -> EN_COURS -> TERMINE, ANNULE before the end;
     *  - EN_COURS: the equipment goes EN_MAINTENANCE;
     *  - TERMINE: at least one intervention, all of them finished; the equipment is back EN_SERVICE when no
     *    other order is in progress; a preventive order moves the next due date of its plan;
     *  - only an OUVERT order without intervention can be deleted.
     */
    @Service
    public static class OrdreService extends CrudService<OrdreTravail, OrdreRequest, OrdreResponse> {
        private static final Map<OrdreTravail.Statut, Set<OrdreTravail.Statut>> TRANSITIONS = Map.of(
                OrdreTravail.Statut.OUVERT, EnumSet.of(OrdreTravail.Statut.PLANIFIE, OrdreTravail.Statut.EN_COURS,
                        OrdreTravail.Statut.ANNULE),
                OrdreTravail.Statut.PLANIFIE, EnumSet.of(OrdreTravail.Statut.EN_COURS, OrdreTravail.Statut.ANNULE),
                OrdreTravail.Statut.EN_COURS, EnumSet.of(OrdreTravail.Statut.TERMINE, OrdreTravail.Statut.ANNULE),
                OrdreTravail.Statut.TERMINE, EnumSet.noneOf(OrdreTravail.Statut.class),
                OrdreTravail.Statut.ANNULE, EnumSet.noneOf(OrdreTravail.Statut.class));

        private final OrdreTravailRepository repository;
        private final EquipementRepository equipementRepository;
        private final IncidentRepository incidentRepository;
        private final PlanMaintenanceRepository planRepository;
        private final EmployeRepository employeRepository;
        private final InterventionRepository interventionRepository;
        private final Clock clock;

        public OrdreService(OrdreTravailRepository repository, EquipementRepository equipementRepository,
                            IncidentRepository incidentRepository, PlanMaintenanceRepository planRepository,
                            EmployeRepository employeRepository, InterventionRepository interventionRepository,
                            Clock clock) {
            this.repository = repository;
            this.equipementRepository = equipementRepository;
            this.incidentRepository = incidentRepository;
            this.planRepository = planRepository;
            this.employeRepository = employeRepository;
            this.interventionRepository = interventionRepository;
            this.clock = clock;
        }

        @Override protected JpaRepository<OrdreTravail, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Ordre de travail"; }
        @Override protected OrdreTravail newEntity() { return new OrdreTravail(); }
        @Override protected Sort sort() { return Sort.by(Sort.Direction.DESC, "dateCreation"); }

        /** Filters: ?statut=, ?typeOrdre=, ?technicienId=, ?equipementId=, ?ouverts=true. */
        @Override
        protected List<OrdreTravail> search(Map<String, String> filters) {
            String statut = filter(filters, "statut");
            String type = filter(filters, "typeOrdre");
            Long technicienId = filterLong(filters, "technicienId");
            Long equipementId = filterLong(filters, "equipementId");
            boolean ouverts = "true".equals(filter(filters, "ouverts"));
            return repository.findAll(sort()).stream()
                    .filter(o -> statut == null || o.getStatut().name().equals(statut))
                    .filter(o -> type == null || o.getTypeOrdre().name().equals(type))
                    .filter(o -> technicienId == null || (o.getTechnicien() != null
                            && Objects.equals(o.getTechnicien().getId(), technicienId)))
                    .filter(o -> equipementId == null || Objects.equals(o.getEquipement().getId(), equipementId))
                    .filter(o -> !ouverts || o.estOuvert())
                    .toList();
        }

        @Override
        @Transactional
        public OrdreResponse create(OrdreRequest request) {
            OrdreTravail ordre = new OrdreTravail();
            apply(request, ordre);
            LocalDateTime maintenant = LocalDateTime.now(clock);
            String prefixe = "OT-" + maintenant.getYear() + "-";
            ordre.setNumero(prefixe + String.format("%05d", repository.countByNumeroStartingWith(prefixe) + 1));
            ordre.setDateCreation(maintenant);
            ordre.setStatut(ordre.getTechnicien() != null && ordre.getDatePrevue() != null
                    ? OrdreTravail.Statut.PLANIFIE : OrdreTravail.Statut.OUVERT);
            return toResponse(repository.save(ordre));
        }

        @Override
        protected void apply(OrdreRequest request, OrdreTravail ordre) {
            if (ordre.getId() != null && !ordre.estOuvert()) {
                throw new BusinessRuleException("Un ordre " + ordre.getStatut() + " ne se modifie plus.");
            }
            Equipement equipement = trouver(equipementRepository, request.equipementId(), "Équipement");
            OrdreTravail.Type type = Enums.required(OrdreTravail.Type.class, request.typeOrdre(), "Type");
            PlanMaintenance plan = trouver(planRepository, request.planId(), "Plan de maintenance");
            Incident incident = trouver(incidentRepository, request.incidentId(), "Incident");
            if (type == OrdreTravail.Type.PREVENTIF && plan == null) {
                throw new BusinessRuleException("Un ordre préventif vient d'un plan de maintenance.");
            }
            if (plan != null && !Objects.equals(plan.getEquipement().getId(), equipement.getId())) {
                throw new BusinessRuleException("Le plan choisi concerne un autre équipement.");
            }
            if (incident != null) {
                if (!incident.estOuvert() && !Objects.equals(incident.getId(),
                        ordre.getIncident() != null ? ordre.getIncident().getId() : null)) {
                    throw new BusinessRuleException("L'incident " + incident.getReference() + " n'est plus ouvert.");
                }
                if (incident.getEquipement() != null
                        && !Objects.equals(incident.getEquipement().getId(), equipement.getId())) {
                    throw new BusinessRuleException("L'incident " + incident.getReference()
                            + " concerne un autre équipement.");
                }
            }
            ordre.setEquipement(equipement);
            ordre.setTypeOrdre(type);
            ordre.setPlan(plan);
            ordre.setIncident(incident);
            ordre.setPriorite(Enums.required(OrdreTravail.Priorite.class, request.priorite(), "Priorité"));
            ordre.setDescription(request.description().trim());
            ordre.setTechnicien(technicienActif(employeRepository, request.technicienId()));
            ordre.setDatePrevue(request.datePrevue());
        }

        /** POST /api/maintenance/ordres/{id}/statut */
        @Transactional
        public OrdreResponse changerStatut(Long id, ChangementStatutRequest request) {
            OrdreTravail ordre = findEntity(id);
            OrdreTravail.Statut cible = Enums.required(OrdreTravail.Statut.class, request.statut(), "Statut");
            if (!TRANSITIONS.get(ordre.getStatut()).contains(cible)) {
                throw new BusinessRuleException("Un ordre " + ordre.getStatut() + " ne peut pas passer à " + cible + ".");
            }
            LocalDateTime maintenant = LocalDateTime.now(clock);
            Equipement equipement = ordre.getEquipement();
            switch (cible) {
                case PLANIFIE -> {
                    if (ordre.getTechnicien() == null || ordre.getDatePrevue() == null) {
                        throw new BusinessRuleException("Choisissez d'abord un technicien et une date prévue.");
                    }
                }
                case EN_COURS -> demarrer(ordre, maintenant);
                case TERMINE -> {
                    List<Intervention> interventions = interventionRepository.findByOrdreId(id);
                    if (interventions.isEmpty()) {
                        throw new BusinessRuleException("Enregistrez au moins une intervention avant de terminer.");
                    }
                    if (interventions.stream().anyMatch(i -> i.getDateFin() == null)) {
                        throw new BusinessRuleException("Une intervention n'est pas terminée.");
                    }
                    ordre.setDateFin(maintenant);
                    LocalDate aujourdhui = maintenant.toLocalDate();
                    equipement.setDateDerniereMaintenance(aujourdhui);
                    if (ordre.getPlan() != null) {
                        PlanMaintenance plan = ordre.getPlan();
                        plan.setDerniereExecution(aujourdhui);
                        plan.setProchaineEcheance(aujourdhui.plusDays(plan.getFrequenceJours()));
                    }
                }
                default -> {
                    if (Textes.nettoyer(request.commentaire()) == null) {
                        throw new BusinessRuleException("Indiquez le motif de l'annulation.");
                    }
                    ordre.setDateFin(maintenant);
                }
            }
            OrdreTravail.Statut avant = ordre.getStatut();
            ordre.setStatut(cible);
            if (avant == OrdreTravail.Statut.EN_COURS) {
                remettreEnService(ordre);
            }
            return toResponse(ordre);
        }

        /** Starts the order (also when its first intervention is recorded). */
        void demarrer(OrdreTravail ordre, LocalDateTime quand) {
            ordre.setStatut(OrdreTravail.Statut.EN_COURS);
            if (ordre.getDateDebut() == null) {
                ordre.setDateDebut(quand);
            }
            if (ordre.getEquipement().getStatut() != Equipement.Statut.HORS_SERVICE) {
                ordre.getEquipement().setStatut(Equipement.Statut.EN_MAINTENANCE);
            }
        }

        /** After an order in progress ends: back in service when no other order of the equipment is in progress. */
        private void remettreEnService(OrdreTravail ordre) {
            Equipement equipement = ordre.getEquipement();
            boolean autreEnCours = repository.findByEquipementId(equipement.getId()).stream()
                    .anyMatch(o -> !Objects.equals(o.getId(), ordre.getId()) && o.getStatut() == OrdreTravail.Statut.EN_COURS);
            if (!autreEnCours && equipement.getStatut() == Equipement.Statut.EN_MAINTENANCE) {
                equipement.setStatut(ordre.getStatut() == OrdreTravail.Statut.TERMINE ? Equipement.Statut.EN_SERVICE
                        : Equipement.Statut.EN_PANNE);
            }
        }

        @Override
        protected void beforeDelete(OrdreTravail ordre) {
            if (ordre.getStatut() != OrdreTravail.Statut.OUVERT || !interventionRepository.findByOrdreId(ordre.getId()).isEmpty()) {
                throw new BusinessRuleException("Seul un ordre ouvert sans intervention se supprime : annulez-le.");
            }
        }

        @Override
        protected OrdreResponse toResponse(OrdreTravail entity) {
            return OrdreResponse.from(entity);
        }
    }

    /**
     * Interventions. The order is still open (an order not started yet starts with its first intervention);
     * the technician is active and never on two interventions at the same time (an intervention without end is
     * still going on); the end is after the start; the start is not before the creation of the order.
     */
    @Service
    public static class InterventionService
            extends CrudService<Intervention, InterventionRequest, InterventionResponse> {
        private final InterventionRepository repository;
        private final OrdreTravailRepository ordreRepository;
        private final EmployeRepository employeRepository;
        private final PieceInterventionRepository pieceRepository;
        private final OrdreService ordreService;

        public InterventionService(InterventionRepository repository, OrdreTravailRepository ordreRepository,
                                   EmployeRepository employeRepository, PieceInterventionRepository pieceRepository,
                                   OrdreService ordreService) {
            this.repository = repository;
            this.ordreRepository = ordreRepository;
            this.employeRepository = employeRepository;
            this.pieceRepository = pieceRepository;
            this.ordreService = ordreService;
        }

        @Override protected JpaRepository<Intervention, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Intervention"; }
        @Override protected Intervention newEntity() { return new Intervention(); }
        @Override protected Sort sort() { return Sort.by(Sort.Direction.DESC, "dateDebut"); }

        /** Filters: ?ordreId=, ?technicienId=. */
        @Override
        protected List<Intervention> search(Map<String, String> filters) {
            Long ordreId = filterLong(filters, "ordreId");
            Long technicienId = filterLong(filters, "technicienId");
            return repository.findAll(sort()).stream()
                    .filter(i -> ordreId == null || Objects.equals(i.getOrdre().getId(), ordreId))
                    .filter(i -> technicienId == null || Objects.equals(i.getTechnicien().getId(), technicienId))
                    .toList();
        }

        @Override
        protected void apply(InterventionRequest request, Intervention intervention) {
            OrdreTravail ordre = trouver(ordreRepository, request.ordreId(), "Ordre de travail");
            if (!ordre.estOuvert()) {
                throw new BusinessRuleException("L'ordre " + ordre.getNumero() + " est " + ordre.getStatut() + ".");
            }
            Employe technicien = technicienActif(employeRepository, request.technicienId());
            if (request.dateFin() != null && !request.dateFin().isAfter(request.dateDebut())) {
                throw new BusinessRuleException("La fin de l'intervention doit être après son début.");
            }
            if (request.dateDebut().isBefore(ordre.getDateCreation())) {
                throw new BusinessRuleException("L'intervention ne peut pas commencer avant la création de l'ordre.");
            }
            LocalDateTime fin = request.dateFin() != null ? request.dateFin() : LocalDateTime.MAX;
            repository.findByTechnicienId(technicien.getId()).stream()
                    .filter(autre -> !Objects.equals(autre.getId(), intervention.getId()))
                    .filter(autre -> autre.getDateDebut().isBefore(fin) && request.dateDebut().isBefore(
                            autre.getDateFin() != null ? autre.getDateFin() : LocalDateTime.MAX))
                    .findFirst()
                    .ifPresent(autre -> {
                        throw new BusinessRuleException(technicien.nomComplet() + " intervient déjà sur l'ordre "
                                + autre.getOrdre().getNumero() + " à ce moment-là.");
                    });
            intervention.setOrdre(ordre);
            intervention.setTechnicien(technicien);
            intervention.setDateDebut(request.dateDebut());
            intervention.setDateFin(request.dateFin());
            intervention.setCompteRendu(Textes.nettoyer(request.compteRendu()));
            if (ordre.getStatut() != OrdreTravail.Statut.EN_COURS) {
                ordreService.demarrer(ordre, request.dateDebut());
            }
            if (ordre.getTechnicien() == null) {
                ordre.setTechnicien(technicien);
            }
        }

        @Override
        protected void beforeDelete(Intervention intervention) {
            if (!pieceRepository.findByInterventionId(intervention.getId()).isEmpty()) {
                throw new BusinessRuleException("Des pièces ont été sorties du stock pour cette intervention.");
            }
            if (!intervention.getOrdre().estOuvert()) {
                throw new BusinessRuleException("L'ordre de travail est clos.");
            }
        }

        @Override
        protected InterventionResponse toResponse(Intervention entity) {
            return InterventionResponse.from(entity);
        }
    }

    /**
     * Spare parts. Each part leaves the stock through a SORTIE movement of the stock module (refused when the
     * warehouse does not hold enough); the order must still be open. A part taken out is neither changed nor
     * deleted (the stock history is kept): an unused part goes back with a stock inventory.
     */
    @Service
    public static class PieceService extends CrudService<PieceIntervention, PieceRequest, PieceResponse> {
        private final PieceInterventionRepository repository;
        private final InterventionRepository interventionRepository;
        private final ArticleStockRepository articleRepository;
        private final EntrepotRepository entrepotRepository;
        private final MouvementStockService mouvementService;

        public PieceService(PieceInterventionRepository repository, InterventionRepository interventionRepository,
                            ArticleStockRepository articleRepository, EntrepotRepository entrepotRepository,
                            MouvementStockService mouvementService) {
            this.repository = repository;
            this.interventionRepository = interventionRepository;
            this.articleRepository = articleRepository;
            this.entrepotRepository = entrepotRepository;
            this.mouvementService = mouvementService;
        }

        @Override protected JpaRepository<PieceIntervention, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Pièce"; }
        @Override protected PieceIntervention newEntity() { return new PieceIntervention(); }

        /** Filters: ?interventionId=. */
        @Override
        protected List<PieceIntervention> search(Map<String, String> filters) {
            Long interventionId = filterLong(filters, "interventionId");
            return repository.findAll(Sort.by(Sort.Direction.DESC, "id")).stream()
                    .filter(p -> interventionId == null || Objects.equals(p.getIntervention().getId(), interventionId))
                    .toList();
        }

        @Override
        protected void apply(PieceRequest request, PieceIntervention piece) {
            if (piece.getId() != null) {
                throw new BusinessRuleException("Une pièce sortie du stock ne se modifie pas.");
            }
            Intervention intervention = trouver(interventionRepository, request.interventionId(), "Intervention");
            if (!intervention.getOrdre().estOuvert()) {
                throw new BusinessRuleException("L'ordre " + intervention.getOrdre().getNumero() + " est clos.");
            }
            ArticleStock article = trouver(articleRepository, request.articleId(), "Article");
            Entrepot entrepot = trouver(entrepotRepository, request.entrepotId(), "Entrepôt");
            MouvementStock mouvement = mouvementService.appliquer(article, entrepot, MouvementStock.Type.SORTIE,
                    request.quantite().negate(), intervention.getOrdre().getNumero(),
                    "Pièce pour " + intervention.getOrdre().getEquipement().getNom());
            piece.setIntervention(intervention);
            piece.setArticle(article);
            piece.setEntrepot(entrepot);
            piece.setQuantite(request.quantite());
            piece.setMouvement(mouvement);
        }

        @Override
        protected void beforeDelete(PieceIntervention piece) {
            throw new BusinessRuleException("Une pièce sortie du stock ne se supprime pas (faites un inventaire).");
        }

        @Override
        protected PieceResponse toResponse(PieceIntervention entity) {
            return PieceResponse.from(entity);
        }
    }
}
