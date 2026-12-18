package com.airport.rh.service;

import com.airport.common.crud.CrudService;
import com.airport.common.exception.BusinessRuleException;
import com.airport.common.exception.ResourceNotFoundException;
import com.airport.common.util.CurrentUser;
import com.airport.common.util.Enums;
import com.airport.common.util.Textes;
import com.airport.rh.dto.RhDto.AffectationRequest;
import com.airport.rh.dto.RhDto.AffectationResponse;
import com.airport.rh.dto.RhDto.CongeRequest;
import com.airport.rh.dto.RhDto.CongeResponse;
import com.airport.rh.dto.RhDto.DecisionRequest;
import com.airport.rh.dto.RhDto.DecisionResponse;
import com.airport.rh.dto.RhDto.PlanningRequest;
import com.airport.rh.dto.RhDto.PlanningResponse;
import com.airport.rh.dto.RhDto.PointageEntreeRequest;
import com.airport.rh.dto.RhDto.PointageResponse;
import com.airport.rh.dto.RhDto.PointageSortieRequest;
import com.airport.rh.entity.AffectationPlanning;
import com.airport.rh.entity.DecisionConge;
import com.airport.rh.entity.DemandeConge;
import com.airport.rh.entity.Employe;
import com.airport.rh.entity.PlanningTravail;
import com.airport.rh.entity.Pointage;
import com.airport.rh.repository.AffectationPlanningRepository;
import com.airport.rh.repository.DecisionCongeRepository;
import com.airport.rh.repository.DemandeCongeRepository;
import com.airport.rh.repository.DepartementRepository;
import com.airport.rh.repository.EmployeRepository;
import com.airport.rh.repository.PlanningTravailRepository;
import com.airport.rh.repository.PointageRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Work schedules, shifts, time clock and leave. */
public final class TempsServices {

    /** A shift lasts at most 12 hours. */
    static final Duration DUREE_MAX_POSTE = Duration.ofHours(12);

    private TempsServices() {
    }

    /** Working days (Monday to Friday) between two dates, both included. */
    public static int joursOuvres(LocalDate debut, LocalDate fin) {
        int jours = 0;
        for (LocalDate jour = debut; !jour.isAfter(fin); jour = jour.plusDays(1)) {
            if (jour.getDayOfWeek() != DayOfWeek.SATURDAY && jour.getDayOfWeek() != DayOfWeek.SUNDAY) {
                jours++;
            }
        }
        return jours;
    }

    @Service
    public static class PlanningService extends CrudService<PlanningTravail, PlanningRequest, PlanningResponse> {
        private final PlanningTravailRepository repository;
        private final DepartementRepository departementRepository;

        public PlanningService(PlanningTravailRepository repository, DepartementRepository departementRepository) {
            this.repository = repository;
            this.departementRepository = departementRepository;
        }

        @Override protected JpaRepository<PlanningTravail, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Planning"; }
        @Override protected PlanningTravail newEntity() { return new PlanningTravail(); }
        @Override protected Sort sort() { return Sort.by(Sort.Direction.DESC, "dateDebut"); }

        @Override
        protected void apply(PlanningRequest request, PlanningTravail planning) {
            if (request.dateFin().isBefore(request.dateDebut())) {
                throw new BusinessRuleException("Le planning finit avant de commencer.");
            }
            if (request.dateDebut().plusDays(62).isBefore(request.dateFin())) {
                throw new BusinessRuleException("Un planning couvre au plus deux mois.");
            }
            planning.setDepartement(trouver(departementRepository, request.departementId(), "Département"));
            planning.setLibelle(request.libelle().trim());
            planning.setDateDebut(request.dateDebut());
            planning.setDateFin(request.dateFin());
            PlanningTravail.Statut statut = Enums.parse(PlanningTravail.Statut.class, request.statut(), "Statut");
            planning.setStatut(statut != null ? statut : PlanningTravail.Statut.BROUILLON);
        }

        @Override
        protected PlanningResponse toResponse(PlanningTravail entity) {
            return PlanningResponse.from(entity);
        }
    }

    /**
     * Shifts. Rules: the day is inside the schedule's period; the employee is active and in the schedule's
     * department; a shift lasts at most 12 h; an employee never has two overlapping shifts the same day;
     * no shift during an approved leave.
     */
    @Service
    public static class AffectationService
            extends CrudService<AffectationPlanning, AffectationRequest, AffectationResponse> {
        private final AffectationPlanningRepository repository;
        private final PlanningTravailRepository planningRepository;
        private final EmployeRepository employeRepository;
        private final DemandeCongeRepository congeRepository;

        public AffectationService(AffectationPlanningRepository repository,
                                  PlanningTravailRepository planningRepository, EmployeRepository employeRepository,
                                  DemandeCongeRepository congeRepository) {
            this.repository = repository;
            this.planningRepository = planningRepository;
            this.employeRepository = employeRepository;
            this.congeRepository = congeRepository;
        }

        @Override protected JpaRepository<AffectationPlanning, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Affectation"; }
        @Override protected AffectationPlanning newEntity() { return new AffectationPlanning(); }
        @Override protected Sort sort() { return Sort.by("dateJour", "heureDebut"); }

        /** Filters: ?planningId=, ?employeId=, ?date=. */
        @Override
        protected List<AffectationPlanning> search(Map<String, String> filters) {
            Long planningId = filterLong(filters, "planningId");
            Long employeId = filterLong(filters, "employeId");
            String date = filter(filters, "date");
            return repository.findAll(sort()).stream()
                    .filter(a -> planningId == null || Objects.equals(a.getPlanning().getId(), planningId))
                    .filter(a -> employeId == null || Objects.equals(a.getEmploye().getId(), employeId))
                    .filter(a -> date == null || a.getDateJour().toString().equals(date))
                    .toList();
        }

        @Override
        protected void apply(AffectationRequest request, AffectationPlanning affectation) {
            PlanningTravail planning = trouver(planningRepository, request.planningId(), "Planning");
            Employe employe = trouver(employeRepository, request.employeId(), "Employé");
            LocalDate jour = request.dateJour();
            if (jour.isBefore(planning.getDateDebut()) || jour.isAfter(planning.getDateFin())) {
                throw new BusinessRuleException("Le jour est en dehors du planning (" + planning.getDateDebut() + " → "
                        + planning.getDateFin() + ").");
            }
            if (employe.getStatut() != Employe.Statut.ACTIF) {
                throw new BusinessRuleException(employe.nomComplet() + " n'est pas actif.");
            }
            if (!Objects.equals(employe.getDepartement().getId(), planning.getDepartement().getId())) {
                throw new BusinessRuleException(employe.nomComplet() + " n'appartient pas au département du planning.");
            }
            if (!request.heureFin().isAfter(request.heureDebut())) {
                throw new BusinessRuleException("La fin du poste doit être après son début.");
            }
            if (Duration.between(request.heureDebut(), request.heureFin()).compareTo(DUREE_MAX_POSTE) > 0) {
                throw new BusinessRuleException("Un poste dure au plus 12 heures.");
            }
            boolean chevauche = repository.findByEmployeIdAndDateJour(employe.getId(), jour).stream()
                    .filter(a -> !Objects.equals(a.getId(), affectation.getId()))
                    .anyMatch(a -> a.getHeureDebut().isBefore(request.heureFin())
                            && request.heureDebut().isBefore(a.getHeureFin()));
            if (chevauche) {
                throw new BusinessRuleException(employe.nomComplet() + " a déjà un poste sur ces horaires le " + jour + ".");
            }
            boolean enConge = congeRepository.findByEmployeId(employe.getId()).stream()
                    .anyMatch(c -> c.getStatut() == DemandeConge.Statut.APPROUVEE && c.couvre(jour));
            if (enConge) {
                throw new BusinessRuleException(employe.nomComplet() + " est en congé le " + jour + ".");
            }
            affectation.setPlanning(planning);
            affectation.setEmploye(employe);
            affectation.setDateJour(jour);
            affectation.setHeureDebut(request.heureDebut());
            affectation.setHeureFin(request.heureFin());
            affectation.setPosteTravail(Textes.nettoyer(request.posteTravail()));
        }

        @Override
        protected AffectationResponse toResponse(AffectationPlanning entity) {
            return AffectationResponse.from(entity);
        }
    }

    /**
     * Time clock. Rules: an employee has one open entry at a time; the exit is after the entry;
     * the delay = minutes after the start of the employee's first shift of the day (0 without shift).
     */
    @Service
    @Transactional(readOnly = true)
    public static class PointageService {
        private final PointageRepository repository;
        private final EmployeRepository employeRepository;
        private final AffectationPlanningRepository affectationRepository;
        private final Clock clock;

        public PointageService(PointageRepository repository, EmployeRepository employeRepository,
                               AffectationPlanningRepository affectationRepository, Clock clock) {
            this.repository = repository;
            this.employeRepository = employeRepository;
            this.affectationRepository = affectationRepository;
            this.clock = clock;
        }

        /** Filters: ?date=, ?employeId=, ?presents=true (still inside). */
        public List<PointageResponse> findAll(Map<String, String> filters) {
            String date = filters.get("date");
            String employeId = filters.get("employeId");
            boolean presents = "true".equals(filters.get("presents"));
            return repository.findAll(Sort.by(Sort.Direction.DESC, "heureEntree")).stream()
                    .filter(p -> date == null || date.isBlank() || p.getDateJour().toString().equals(date))
                    .filter(p -> employeId == null || employeId.isBlank()
                            || p.getEmploye().getId().toString().equals(employeId))
                    .filter(p -> !presents || p.getHeureSortie() == null)
                    .map(PointageResponse::from)
                    .toList();
        }

        @Transactional
        public PointageResponse entree(PointageEntreeRequest request) {
            Employe employe = employeRepository.findById(request.employeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Employé", request.employeId()));
            if (employe.getStatut() != Employe.Statut.ACTIF) {
                throw new BusinessRuleException(employe.nomComplet() + " n'est pas actif.");
            }
            repository.findFirstByEmployeIdAndHeureSortieIsNull(employe.getId()).ifPresent(p -> {
                throw new BusinessRuleException(employe.nomComplet() + " est déjà pointé(e) depuis "
                        + p.getHeureEntree() + " : enregistrez d'abord sa sortie.");
            });
            LocalDateTime entree = request.heureEntree() != null ? request.heureEntree() : LocalDateTime.now(clock);
            Pointage pointage = new Pointage();
            pointage.setEmploye(employe);
            pointage.setDateJour(entree.toLocalDate());
            pointage.setHeureEntree(entree);
            pointage.setRetardMinutes(retard(employe.getId(), entree));
            return PointageResponse.from(repository.save(pointage));
        }

        @Transactional
        public PointageResponse sortie(Long id, PointageSortieRequest request) {
            Pointage pointage = repository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Pointage", id));
            if (pointage.getHeureSortie() != null) {
                throw new BusinessRuleException("La sortie est déjà enregistrée.");
            }
            LocalDateTime sortie = request != null && request.heureSortie() != null ? request.heureSortie()
                    : LocalDateTime.now(clock);
            if (!sortie.isAfter(pointage.getHeureEntree())) {
                throw new BusinessRuleException("La sortie doit être après l'entrée.");
            }
            pointage.setHeureSortie(sortie);
            return PointageResponse.from(pointage);
        }

        int retard(Long employeId, LocalDateTime entree) {
            return affectationRepository.findByEmployeIdAndDateJour(employeId, entree.toLocalDate()).stream()
                    .min(Comparator.comparing(AffectationPlanning::getHeureDebut))
                    .map(a -> (int) Math.max(0, Duration.between(a.getHeureDebut(), entree.toLocalTime()).toMinutes()))
                    .orElse(0);
        }
    }

    /**
     * Leave requests. Rules: at least one working day; no overlap with another request of the employee
     * that is pending or approved; an annual leave needs enough balance.
     * Decision: APPROUVEE (annual leave deducted from the balance) or REFUSEE (comment mandatory), once.
     * A pending or approved leave that has not started can be cancelled (balance given back).
     */
    @Service
    public static class CongeService extends CrudService<DemandeConge, CongeRequest, CongeResponse> {
        private static final EnumSet<DemandeConge.Statut> ACTIFS =
                EnumSet.of(DemandeConge.Statut.EN_ATTENTE, DemandeConge.Statut.APPROUVEE);

        private final DemandeCongeRepository repository;
        private final EmployeRepository employeRepository;
        private final DecisionCongeRepository decisionRepository;
        private final Clock clock;

        public CongeService(DemandeCongeRepository repository, EmployeRepository employeRepository,
                            DecisionCongeRepository decisionRepository, Clock clock) {
            this.repository = repository;
            this.employeRepository = employeRepository;
            this.decisionRepository = decisionRepository;
            this.clock = clock;
        }

        @Override protected JpaRepository<DemandeConge, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Demande de congé"; }
        @Override protected DemandeConge newEntity() { return new DemandeConge(); }
        @Override protected Sort sort() { return Sort.by(Sort.Direction.DESC, "dateDemande"); }

        @Override
        protected List<DemandeConge> search(Map<String, String> filters) {
            String statut = filter(filters, "statut");
            Long employeId = filterLong(filters, "employeId");
            return repository.findAll(sort()).stream()
                    .filter(d -> statut == null || d.getStatut().name().equals(statut))
                    .filter(d -> employeId == null || Objects.equals(d.getEmploye().getId(), employeId))
                    .toList();
        }

        @Override
        protected void apply(CongeRequest request, DemandeConge demande) {
            if (demande.getId() != null && demande.getStatut() != DemandeConge.Statut.EN_ATTENTE) {
                throw new BusinessRuleException("Seule une demande en attente peut être modifiée.");
            }
            if (request.dateFin().isBefore(request.dateDebut())) {
                throw new BusinessRuleException("Le congé finit avant de commencer.");
            }
            int jours = joursOuvres(request.dateDebut(), request.dateFin());
            if (jours == 0) {
                throw new BusinessRuleException("La période ne contient aucun jour ouvré.");
            }
            Employe employe = trouver(employeRepository, request.employeId(), "Employé");
            boolean chevauche = repository.findByEmployeId(employe.getId()).stream()
                    .filter(d -> !Objects.equals(d.getId(), demande.getId()) && ACTIFS.contains(d.getStatut()))
                    .anyMatch(d -> !d.getDateDebut().isAfter(request.dateFin())
                            && !request.dateDebut().isAfter(d.getDateFin()));
            if (chevauche) {
                throw new BusinessRuleException(employe.nomComplet() + " a déjà une demande de congé sur cette période.");
            }
            DemandeConge.Type type = Enums.required(DemandeConge.Type.class, request.typeConge(), "Type de congé");
            if (type == DemandeConge.Type.ANNUEL && employe.getSoldeConges().compareTo(BigDecimal.valueOf(jours)) < 0) {
                throw new BusinessRuleException("Solde insuffisant : " + jours + " jour(s) demandé(s), "
                        + employe.getSoldeConges() + " disponible(s).");
            }
            demande.setEmploye(employe);
            demande.setTypeConge(type);
            demande.setDateDebut(request.dateDebut());
            demande.setDateFin(request.dateFin());
            demande.setNombreJours(BigDecimal.valueOf(jours));
            demande.setMotif(Textes.nettoyer(request.motif()));
            if (demande.getDateDemande() == null) {
                demande.setDateDemande(LocalDateTime.now(clock));
            }
        }

        /** POST /api/rh/conges/{id}/decision */
        @Transactional
        public CongeResponse decider(Long id, DecisionRequest request) {
            DemandeConge demande = findEntity(id);
            if (demande.getStatut() != DemandeConge.Statut.EN_ATTENTE || decisionRepository.existsByDemandeId(id)) {
                throw new BusinessRuleException("Cette demande a déjà été traitée.");
            }
            DemandeConge.Statut decision = Enums.required(DemandeConge.Statut.class, request.decision(), "Décision");
            if (decision != DemandeConge.Statut.APPROUVEE && decision != DemandeConge.Statut.REFUSEE) {
                throw new BusinessRuleException("La décision est APPROUVEE ou REFUSEE.");
            }
            String commentaire = Textes.nettoyer(request.commentaire());
            if (decision == DemandeConge.Statut.REFUSEE && commentaire == null) {
                throw new BusinessRuleException("Un refus doit être motivé.");
            }
            Employe employe = demande.getEmploye();
            if (decision == DemandeConge.Statut.APPROUVEE && demande.getTypeConge() == DemandeConge.Type.ANNUEL) {
                if (employe.getSoldeConges().compareTo(demande.getNombreJours()) < 0) {
                    throw new BusinessRuleException("Solde insuffisant au moment de la décision.");
                }
                employe.setSoldeConges(employe.getSoldeConges().subtract(demande.getNombreJours()));
            }
            DecisionConge ligne = new DecisionConge();
            ligne.setDemande(demande);
            ligne.setDecision(decision);
            ligne.setCommentaire(commentaire);
            ligne.setDecideur(CurrentUser.email());
            ligne.setDateDecision(LocalDateTime.now(clock));
            decisionRepository.save(ligne);
            demande.setStatut(decision);
            return toResponse(demande);
        }

        /** POST /api/rh/conges/{id}/annulation */
        @Transactional
        public CongeResponse annuler(Long id) {
            DemandeConge demande = findEntity(id);
            if (!ACTIFS.contains(demande.getStatut())) {
                throw new BusinessRuleException("Cette demande n'est plus active.");
            }
            if (!demande.getDateDebut().isAfter(LocalDate.now(clock))) {
                throw new BusinessRuleException("Un congé déjà commencé ne peut plus être annulé.");
            }
            if (demande.getStatut() == DemandeConge.Statut.APPROUVEE && demande.getTypeConge() == DemandeConge.Type.ANNUEL) {
                Employe employe = demande.getEmploye();
                employe.setSoldeConges(employe.getSoldeConges().add(demande.getNombreJours()));
            }
            demande.setStatut(DemandeConge.Statut.ANNULEE);
            return toResponse(demande);
        }

        public List<DecisionResponse> decisions() {
            return decisionRepository.findAll(Sort.by(Sort.Direction.DESC, "dateDecision")).stream()
                    .map(DecisionResponse::from).toList();
        }

        @Override
        protected void beforeDelete(DemandeConge demande) {
            if (demande.getStatut() != DemandeConge.Statut.EN_ATTENTE) {
                throw new BusinessRuleException("Une demande traitée ne se supprime pas : annulez-la.");
            }
        }

        @Override
        protected CongeResponse toResponse(DemandeConge entity) {
            return CongeResponse.from(entity);
        }
    }
}
