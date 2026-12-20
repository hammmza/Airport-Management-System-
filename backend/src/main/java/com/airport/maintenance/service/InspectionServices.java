package com.airport.maintenance.service;

import com.airport.common.crud.ChangementStatutRequest;
import com.airport.common.crud.CrudService;
import com.airport.common.crud.Indicateur;
import com.airport.common.exception.BusinessRuleException;
import com.airport.common.util.Enums;
import com.airport.common.util.Textes;
import com.airport.maintenance.dto.MaintenanceDto.ActionCorrectiveRequest;
import com.airport.maintenance.dto.MaintenanceDto.ActionCorrectiveResponse;
import com.airport.maintenance.dto.MaintenanceDto.BilanRequest;
import com.airport.maintenance.dto.MaintenanceDto.ConstatRequest;
import com.airport.maintenance.dto.MaintenanceDto.ConstatResponse;
import com.airport.maintenance.dto.MaintenanceDto.ExerciceRequest;
import com.airport.maintenance.dto.MaintenanceDto.ExerciceResponse;
import com.airport.maintenance.dto.MaintenanceDto.InspectionRequest;
import com.airport.maintenance.dto.MaintenanceDto.InspectionResponse;
import com.airport.maintenance.dto.MaintenanceDto.ParticipantRequest;
import com.airport.maintenance.dto.MaintenanceDto.ParticipantResponse;
import com.airport.maintenance.entity.ActionCorrective;
import com.airport.maintenance.entity.ConstatInspection;
import com.airport.maintenance.entity.Equipement;
import com.airport.maintenance.entity.ExerciceUrgence;
import com.airport.maintenance.entity.Gravite;
import com.airport.maintenance.entity.Incident;
import com.airport.maintenance.entity.InspectionAeroport;
import com.airport.maintenance.entity.OrdreTravail;
import com.airport.maintenance.entity.ParticipantExerciceUrgence;
import com.airport.maintenance.repository.ActionCorrectiveRepository;
import com.airport.maintenance.repository.ConstatInspectionRepository;
import com.airport.maintenance.repository.EquipementRepository;
import com.airport.maintenance.repository.ExerciceUrgenceRepository;
import com.airport.maintenance.repository.IncidentRepository;
import com.airport.maintenance.repository.InspectionAeroportRepository;
import com.airport.maintenance.repository.OrdreTravailRepository;
import com.airport.maintenance.repository.ParticipantExerciceUrgenceRepository;
import com.airport.maintenance.repository.PlanMaintenanceRepository;
import com.airport.operations.repository.TerminalRepository;
import com.airport.rh.entity.Employe;
import com.airport.rh.repository.EmployeRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Airport inspections, findings, corrective actions, emergency drills and the maintenance dashboard. */
public final class InspectionServices {

    private InspectionServices() {
    }

    /**
     * Inspections. Reference INS-YYYY-NNNNN; PLANIFIEE -> REALISEE (not before its date) -> CLOTUREE.
     * Closing needs a conclusion, a corrective action for every major or critical finding, and every action done.
     */
    @Service
    public static class InspectionService extends CrudService<InspectionAeroport, InspectionRequest, InspectionResponse> {
        private final InspectionAeroportRepository repository;
        private final TerminalRepository terminalRepository;
        private final ConstatInspectionRepository constatRepository;
        private final ActionCorrectiveRepository actionRepository;
        private final Clock clock;

        public InspectionService(InspectionAeroportRepository repository, TerminalRepository terminalRepository,
                                 ConstatInspectionRepository constatRepository,
                                 ActionCorrectiveRepository actionRepository, Clock clock) {
            this.repository = repository;
            this.terminalRepository = terminalRepository;
            this.constatRepository = constatRepository;
            this.actionRepository = actionRepository;
            this.clock = clock;
        }

        @Override protected JpaRepository<InspectionAeroport, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Inspection"; }
        @Override protected InspectionAeroport newEntity() { return new InspectionAeroport(); }
        @Override protected Sort sort() { return Sort.by(Sort.Direction.DESC, "dateInspection"); }

        @Override
        protected List<InspectionAeroport> search(Map<String, String> filters) {
            String statut = filter(filters, "statut");
            String type = filter(filters, "typeInspection");
            return repository.findAll(sort()).stream()
                    .filter(i -> statut == null || i.getStatut().name().equals(statut))
                    .filter(i -> type == null || i.getTypeInspection().name().equals(type))
                    .toList();
        }

        @Override
        @Transactional
        public InspectionResponse create(InspectionRequest request) {
            InspectionAeroport inspection = new InspectionAeroport();
            apply(request, inspection);
            String prefixe = "INS-" + request.dateInspection().getYear() + "-";
            inspection.setReference(prefixe + String.format("%05d", repository.countByReferenceStartingWith(prefixe) + 1));
            return toResponse(repository.save(inspection));
        }

        @Override
        protected void apply(InspectionRequest request, InspectionAeroport inspection) {
            if (inspection.getStatut() == InspectionAeroport.Statut.CLOTUREE) {
                throw new BusinessRuleException("Une inspection clôturée ne se modifie plus.");
            }
            inspection.setTypeInspection(Enums.required(InspectionAeroport.Type.class, request.typeInspection(), "Type"));
            inspection.setTerminal(trouver(terminalRepository, request.terminalId(), "Terminal"));
            inspection.setZoneInspectee(request.zoneInspectee().trim());
            inspection.setDateInspection(request.dateInspection());
            inspection.setInspecteur(request.inspecteur().trim());
            inspection.setConclusion(Textes.nettoyer(request.conclusion()));
        }

        /** POST /api/maintenance/inspections/{id}/statut (the comment becomes the conclusion when closing). */
        @Transactional
        public InspectionResponse changerStatut(Long id, ChangementStatutRequest request) {
            InspectionAeroport inspection = findEntity(id);
            InspectionAeroport.Statut cible = Enums.required(InspectionAeroport.Statut.class, request.statut(), "Statut");
            if (cible == InspectionAeroport.Statut.REALISEE) {
                if (inspection.getStatut() != InspectionAeroport.Statut.PLANIFIEE) {
                    throw new BusinessRuleException("Seule une inspection planifiée peut être réalisée.");
                }
                if (inspection.getDateInspection().isAfter(LocalDate.now(clock))) {
                    throw new BusinessRuleException("L'inspection est prévue le " + inspection.getDateInspection() + ".");
                }
            } else if (cible == InspectionAeroport.Statut.CLOTUREE) {
                if (inspection.getStatut() != InspectionAeroport.Statut.REALISEE) {
                    throw new BusinessRuleException("Seule une inspection réalisée peut être clôturée.");
                }
                String conclusion = Textes.nettoyer(request.commentaire());
                if (conclusion != null) {
                    inspection.setConclusion(conclusion);
                }
                if (inspection.getConclusion() == null) {
                    throw new BusinessRuleException("La conclusion est obligatoire pour clôturer.");
                }
                for (ConstatInspection constat : constatRepository.findByInspectionId(id)) {
                    List<ActionCorrective> actions = actionRepository.findByConstatId(constat.getId());
                    if (constat.getGravite() != Gravite.MINEURE && actions.isEmpty()) {
                        throw new BusinessRuleException("Le constat « " + constat.getDescription()
                                + " » n'a pas d'action corrective.");
                    }
                    if (actions.stream().anyMatch(a -> !a.estFaite())) {
                        throw new BusinessRuleException("Une action corrective n'est pas réalisée.");
                    }
                }
            } else {
                throw new BusinessRuleException("Une inspection ne revient pas à l'état planifié.");
            }
            inspection.setStatut(cible);
            return toResponse(inspection);
        }

        @Override
        protected void beforeDelete(InspectionAeroport inspection) {
            if (inspection.getStatut() != InspectionAeroport.Statut.PLANIFIEE
                    || !constatRepository.findByInspectionId(inspection.getId()).isEmpty()) {
                throw new BusinessRuleException("Seule une inspection planifiée sans constat se supprime.");
            }
        }

        @Override
        protected InspectionResponse toResponse(InspectionAeroport entity) {
            List<ConstatInspection> constats = constatRepository.findByInspectionId(entity.getId());
            long ouvertes = constats.stream()
                    .flatMap(c -> actionRepository.findByConstatId(c.getId()).stream())
                    .filter(a -> !a.estFaite()).count();
            return InspectionResponse.from(entity, constats.size(), ouvertes);
        }
    }

    /** Findings: recorded on a done (not closed) inspection; a critical one puts its equipment EN_PANNE. */
    @Service
    public static class ConstatService extends CrudService<ConstatInspection, ConstatRequest, ConstatResponse> {
        private final ConstatInspectionRepository repository;
        private final InspectionAeroportRepository inspectionRepository;
        private final EquipementRepository equipementRepository;
        private final ActionCorrectiveRepository actionRepository;

        public ConstatService(ConstatInspectionRepository repository, InspectionAeroportRepository inspectionRepository,
                              EquipementRepository equipementRepository, ActionCorrectiveRepository actionRepository) {
            this.repository = repository;
            this.inspectionRepository = inspectionRepository;
            this.equipementRepository = equipementRepository;
            this.actionRepository = actionRepository;
        }

        @Override protected JpaRepository<ConstatInspection, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Constat"; }
        @Override protected ConstatInspection newEntity() { return new ConstatInspection(); }

        @Override
        protected List<ConstatInspection> search(Map<String, String> filters) {
            Long inspectionId = filterLong(filters, "inspectionId");
            return repository.findAll(Sort.by(Sort.Direction.DESC, "id")).stream()
                    .filter(c -> inspectionId == null || Objects.equals(c.getInspection().getId(), inspectionId))
                    .toList();
        }

        @Override
        protected void apply(ConstatRequest request, ConstatInspection constat) {
            InspectionAeroport inspection = trouver(inspectionRepository, request.inspectionId(), "Inspection");
            if (inspection.getStatut() != InspectionAeroport.Statut.REALISEE) {
                throw new BusinessRuleException("Les constats s'enregistrent sur une inspection réalisée et non clôturée.");
            }
            Gravite gravite = Enums.required(Gravite.class, request.gravite(), "Gravité");
            Equipement equipement = trouver(equipementRepository, request.equipementId(), "Équipement");
            constat.setInspection(inspection);
            constat.setDescription(request.description().trim());
            constat.setGravite(gravite);
            constat.setEquipement(equipement);
            if (equipement != null && gravite == Gravite.CRITIQUE && equipement.getStatut() == Equipement.Statut.EN_SERVICE) {
                equipement.setStatut(Equipement.Statut.EN_PANNE);
            }
        }

        @Override
        protected void beforeDelete(ConstatInspection constat) {
            if (constat.getInspection().getStatut() == InspectionAeroport.Statut.CLOTUREE
                    || !actionRepository.findByConstatId(constat.getId()).isEmpty()) {
                throw new BusinessRuleException("Ce constat a des actions correctives ou son inspection est clôturée.");
            }
        }

        @Override
        protected ConstatResponse toResponse(ConstatInspection entity) {
            return ConstatResponse.from(entity);
        }
    }

    /**
     * Corrective actions: from a finding or from an incident (exactly one); not added to a closed inspection
     * or to a closed / cancelled incident; the due date is not in the past.
     * Status A_FAIRE -> EN_COURS -> REALISEE -> VERIFIEE (REALISEE -> EN_COURS when the check fails).
     */
    @Service
    public static class ActionCorrectiveService
            extends CrudService<ActionCorrective, ActionCorrectiveRequest, ActionCorrectiveResponse> {
        private final ActionCorrectiveRepository repository;
        private final ConstatInspectionRepository constatRepository;
        private final IncidentRepository incidentRepository;
        private final Clock clock;

        public ActionCorrectiveService(ActionCorrectiveRepository repository,
                                       ConstatInspectionRepository constatRepository,
                                       IncidentRepository incidentRepository, Clock clock) {
            this.repository = repository;
            this.constatRepository = constatRepository;
            this.incidentRepository = incidentRepository;
            this.clock = clock;
        }

        @Override protected JpaRepository<ActionCorrective, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Action corrective"; }
        @Override protected ActionCorrective newEntity() { return new ActionCorrective(); }
        @Override protected Sort sort() { return Sort.by("echeance"); }

        /** Filters: ?statut=, ?enRetard=true, ?constatId=, ?incidentId=. */
        @Override
        protected List<ActionCorrective> search(Map<String, String> filters) {
            String statut = filter(filters, "statut");
            boolean enRetard = "true".equals(filter(filters, "enRetard"));
            Long constatId = filterLong(filters, "constatId");
            Long incidentId = filterLong(filters, "incidentId");
            LocalDate aujourdhui = LocalDate.now(clock);
            return repository.findAll(sort()).stream()
                    .filter(a -> statut == null || a.getStatut().name().equals(statut))
                    .filter(a -> !enRetard || (!a.estFaite() && a.getEcheance().isBefore(aujourdhui)))
                    .filter(a -> constatId == null || (a.getConstat() != null
                            && Objects.equals(a.getConstat().getId(), constatId)))
                    .filter(a -> incidentId == null || (a.getIncident() != null
                            && Objects.equals(a.getIncident().getId(), incidentId)))
                    .toList();
        }

        @Override
        protected void apply(ActionCorrectiveRequest request, ActionCorrective action) {
            if ((request.constatId() == null) == (request.incidentId() == null)) {
                throw new BusinessRuleException("Une action corrective vient d'un constat ou d'un incident (un seul).");
            }
            if (action.estFaite()) {
                throw new BusinessRuleException("Une action réalisée ne se modifie plus.");
            }
            ConstatInspection constat = trouver(constatRepository, request.constatId(), "Constat");
            Incident incident = trouver(incidentRepository, request.incidentId(), "Incident");
            if (constat != null && constat.getInspection().getStatut() == InspectionAeroport.Statut.CLOTUREE) {
                throw new BusinessRuleException("L'inspection " + constat.getInspection().getReference() + " est clôturée.");
            }
            if (incident != null && (incident.getStatut() == Incident.Statut.CLOS
                    || incident.getStatut() == Incident.Statut.ANNULE)) {
                throw new BusinessRuleException("L'incident " + incident.getReference() + " est " + incident.getStatut() + ".");
            }
            if (action.getId() == null && request.echeance().isBefore(LocalDate.now(clock))) {
                throw new BusinessRuleException("L'échéance ne peut pas être dans le passé.");
            }
            action.setConstat(constat);
            action.setIncident(incident);
            action.setDescription(request.description().trim());
            action.setResponsable(request.responsable().trim());
            action.setEcheance(request.echeance());
        }

        /** POST /api/maintenance/actions-correctives/{id}/statut */
        @Transactional
        public ActionCorrectiveResponse changerStatut(Long id, ChangementStatutRequest request) {
            ActionCorrective action = findEntity(id);
            ActionCorrective.Statut cible = Enums.required(ActionCorrective.Statut.class, request.statut(), "Statut");
            ActionCorrective.Statut actuel = action.getStatut();
            boolean permis = switch (cible) {
                case EN_COURS -> actuel == ActionCorrective.Statut.A_FAIRE || actuel == ActionCorrective.Statut.REALISEE;
                case REALISEE -> actuel == ActionCorrective.Statut.A_FAIRE || actuel == ActionCorrective.Statut.EN_COURS;
                case VERIFIEE -> actuel == ActionCorrective.Statut.REALISEE;
                case A_FAIRE -> false;
            };
            if (!permis) {
                throw new BusinessRuleException("Une action " + actuel + " ne peut pas passer à " + cible + ".");
            }
            action.setStatut(cible);
            action.setDateRealisation(cible == ActionCorrective.Statut.EN_COURS ? null
                    : action.getDateRealisation() != null ? action.getDateRealisation() : LocalDate.now(clock));
            return toResponse(action);
        }

        @Override
        protected void beforeDelete(ActionCorrective action) {
            if (action.getStatut() != ActionCorrective.Statut.A_FAIRE) {
                throw new BusinessRuleException("Seule une action pas encore commencée se supprime.");
            }
        }

        @Override
        protected ActionCorrectiveResponse toResponse(ActionCorrective entity) {
            return ActionCorrectiveResponse.from(entity, LocalDate.now(clock));
        }
    }

    /**
     * Emergency drills. Changed only while PLANIFIE. POST /{id}/bilan: REALISE (the drill time is past,
     * a report and at least one participant are needed) or ANNULE (reason needed).
     */
    @Service
    public static class ExerciceService extends CrudService<ExerciceUrgence, ExerciceRequest, ExerciceResponse> {
        private final ExerciceUrgenceRepository repository;
        private final TerminalRepository terminalRepository;
        private final ParticipantExerciceUrgenceRepository participantRepository;
        private final Clock clock;

        public ExerciceService(ExerciceUrgenceRepository repository, TerminalRepository terminalRepository,
                               ParticipantExerciceUrgenceRepository participantRepository, Clock clock) {
            this.repository = repository;
            this.terminalRepository = terminalRepository;
            this.participantRepository = participantRepository;
            this.clock = clock;
        }

        @Override protected JpaRepository<ExerciceUrgence, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Exercice d'urgence"; }
        @Override protected ExerciceUrgence newEntity() { return new ExerciceUrgence(); }
        @Override protected Sort sort() { return Sort.by(Sort.Direction.DESC, "dateHeure"); }

        @Override
        protected void apply(ExerciceRequest request, ExerciceUrgence exercice) {
            if (exercice.getStatut() != ExerciceUrgence.Statut.PLANIFIE) {
                throw new BusinessRuleException("Un exercice " + exercice.getStatut() + " ne se modifie plus.");
            }
            exercice.setIntitule(request.intitule().trim());
            exercice.setTypeExercice(Enums.required(ExerciceUrgence.Type.class, request.typeExercice(), "Type"));
            exercice.setDateHeure(request.dateHeure());
            exercice.setLieu(request.lieu().trim());
            exercice.setTerminal(trouver(terminalRepository, request.terminalId(), "Terminal"));
            exercice.setDureeMinutes(request.dureeMinutes());
        }

        @Transactional
        public ExerciceResponse bilan(Long id, BilanRequest request) {
            ExerciceUrgence exercice = findEntity(id);
            if (exercice.getStatut() != ExerciceUrgence.Statut.PLANIFIE) {
                throw new BusinessRuleException("Le bilan de cet exercice est déjà fait.");
            }
            ExerciceUrgence.Statut cible = Enums.required(ExerciceUrgence.Statut.class, request.statut(), "Statut");
            String bilan = Textes.nettoyer(request.bilan());
            if (cible == ExerciceUrgence.Statut.PLANIFIE) {
                throw new BusinessRuleException("Le bilan est REALISE ou ANNULE.");
            }
            if (bilan == null) {
                throw new BusinessRuleException(cible == ExerciceUrgence.Statut.REALISE
                        ? "Le bilan de l'exercice est obligatoire." : "Indiquez le motif de l'annulation.");
            }
            if (cible == ExerciceUrgence.Statut.REALISE) {
                if (exercice.getDateHeure().isAfter(LocalDateTime.now(clock))) {
                    throw new BusinessRuleException("L'exercice n'a pas encore eu lieu.");
                }
                if (participantRepository.findByExerciceId(id).isEmpty()) {
                    throw new BusinessRuleException("Inscrivez les participants avant le bilan.");
                }
            }
            exercice.setStatut(cible);
            exercice.setBilan(bilan);
            return toResponse(exercice);
        }

        @Override
        protected void beforeDelete(ExerciceUrgence exercice) {
            if (exercice.getStatut() == ExerciceUrgence.Statut.REALISE) {
                throw new BusinessRuleException("Un exercice réalisé est conservé.");
            }
        }

        @Override
        protected ExerciceResponse toResponse(ExerciceUrgence entity) {
            List<ParticipantExerciceUrgence> participants = participantRepository.findByExerciceId(entity.getId());
            long presents = participants.stream().filter(p -> Boolean.TRUE.equals(p.getPresent())).count();
            return ExerciceResponse.from(entity, participants.size(), presents);
        }
    }

    /**
     * Drill participants: active employees, once per drill, not on a cancelled or done drill
     * (except to record the attendance); the attendance is recorded only once the drill time is past.
     */
    @Service
    public static class ParticipantService
            extends CrudService<ParticipantExerciceUrgence, ParticipantRequest, ParticipantResponse> {
        private final ParticipantExerciceUrgenceRepository repository;
        private final ExerciceUrgenceRepository exerciceRepository;
        private final EmployeRepository employeRepository;
        private final Clock clock;

        public ParticipantService(ParticipantExerciceUrgenceRepository repository,
                                  ExerciceUrgenceRepository exerciceRepository, EmployeRepository employeRepository,
                                  Clock clock) {
            this.repository = repository;
            this.exerciceRepository = exerciceRepository;
            this.employeRepository = employeRepository;
            this.clock = clock;
        }

        @Override protected JpaRepository<ParticipantExerciceUrgence, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Participant"; }
        @Override protected ParticipantExerciceUrgence newEntity() { return new ParticipantExerciceUrgence(); }

        @Override
        protected List<ParticipantExerciceUrgence> search(Map<String, String> filters) {
            Long exerciceId = filterLong(filters, "exerciceId");
            return repository.findAll(sort()).stream()
                    .filter(p -> exerciceId == null || Objects.equals(p.getExercice().getId(), exerciceId))
                    .toList();
        }

        @Override
        protected void apply(ParticipantRequest request, ParticipantExerciceUrgence participant) {
            ExerciceUrgence exercice = trouver(exerciceRepository, request.exerciceId(), "Exercice");
            Employe employe = trouver(employeRepository, request.employeId(), "Employé");
            if (exercice.getStatut() == ExerciceUrgence.Statut.ANNULE) {
                throw new BusinessRuleException("L'exercice est annulé.");
            }
            boolean nouveau = participant.getId() == null
                    || !Objects.equals(participant.getEmploye().getId(), employe.getId())
                    || !Objects.equals(participant.getExercice().getId(), exercice.getId());
            if (nouveau) {
                if (exercice.getStatut() != ExerciceUrgence.Statut.PLANIFIE) {
                    throw new BusinessRuleException("Le bilan de l'exercice est fait : la liste est close.");
                }
                if (employe.getStatut() != Employe.Statut.ACTIF) {
                    throw new BusinessRuleException(employe.nomComplet() + " n'est pas actif.");
                }
                if (repository.existsByExerciceIdAndEmployeId(exercice.getId(), employe.getId())) {
                    throw new BusinessRuleException(employe.nomComplet() + " participe déjà à cet exercice.");
                }
            }
            if (request.present() != null && exercice.getDateHeure().isAfter(LocalDateTime.now(clock))) {
                throw new BusinessRuleException("La présence se note après l'exercice.");
            }
            participant.setExercice(exercice);
            participant.setEmploye(employe);
            participant.setRoleExercice(Textes.nettoyer(request.roleExercice()));
            participant.setPresent(request.present());
        }

        @Override
        protected ParticipantResponse toResponse(ParticipantExerciceUrgence entity) {
            return ParticipantResponse.from(entity);
        }
    }

    /** GET /api/maintenance/tableau-de-bord */
    @Service
    @Transactional(readOnly = true)
    public static class MaintenanceDashboardService {
        private final EquipementRepository equipementRepository;
        private final OrdreTravailRepository ordreRepository;
        private final PlanMaintenanceRepository planRepository;
        private final ActionCorrectiveRepository actionRepository;
        private final ExerciceUrgenceRepository exerciceRepository;
        private final Clock clock;

        public MaintenanceDashboardService(EquipementRepository equipementRepository,
                                           OrdreTravailRepository ordreRepository,
                                           PlanMaintenanceRepository planRepository,
                                           ActionCorrectiveRepository actionRepository,
                                           ExerciceUrgenceRepository exerciceRepository, Clock clock) {
            this.equipementRepository = equipementRepository;
            this.ordreRepository = ordreRepository;
            this.planRepository = planRepository;
            this.actionRepository = actionRepository;
            this.exerciceRepository = exerciceRepository;
            this.clock = clock;
        }

        public List<Indicateur> indicateurs() {
            LocalDate aujourdhui = LocalDate.now(clock);
            List<Equipement> equipements = equipementRepository.findAll();
            long horsService = equipements.stream().filter(e -> e.getStatut() == Equipement.Statut.EN_PANNE
                    || e.getStatut() == Equipement.Statut.HORS_SERVICE).count();
            long disponibilite = equipements.isEmpty() ? 100
                    : Math.round(100.0 * equipements.stream().filter(e -> e.getStatut() == Equipement.Statut.EN_SERVICE)
                            .count() / equipements.size());
            List<OrdreTravail> ordres = ordreRepository.findAll();
            long ouverts = ordres.stream().filter(OrdreTravail::estOuvert).count();
            long urgents = ordres.stream()
                    .filter(o -> o.estOuvert() && o.getPriorite() == OrdreTravail.Priorite.URGENTE).count();
            long plansEnRetard = planRepository.findAll().stream()
                    .filter(p -> p.isActif() && p.getProchaineEcheance().isBefore(aujourdhui)).count();
            long actionsEnRetard = actionRepository.findAll().stream()
                    .filter(a -> !a.estFaite() && a.getEcheance().isBefore(aujourdhui)).count();
            String prochainExercice = exerciceRepository.findAll().stream()
                    .filter(e -> e.getStatut() == ExerciceUrgence.Statut.PLANIFIE)
                    .min(Comparator.comparing(ExerciceUrgence::getDateHeure))
                    .map(e -> e.getDateHeure().toLocalDate().toString()).orElse("—");
            return List.of(
                    Indicateur.of("Disponibilité", disponibilite + " %", "équipements en service",
                            disponibilite >= 90 ? "success" : "warning"),
                    Indicateur.of("En panne", horsService, "en panne ou hors service", horsService > 0 ? "danger" : "success"),
                    Indicateur.of("Ordres ouverts", ouverts, urgents + " urgent(s)", urgents > 0 ? "warning" : "info"),
                    Indicateur.of("Préventif en retard", plansEnRetard, "plans échus", plansEnRetard > 0 ? "warning" : "success"),
                    Indicateur.of("Actions en retard", actionsEnRetard, "actions correctives échues",
                            actionsEnRetard > 0 ? "danger" : "success"),
                    Indicateur.of("Prochain exercice", prochainExercice, "exercice d'urgence planifié", "neutral"));
        }
    }
}
