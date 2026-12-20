package com.airport.maintenance.service;

import com.airport.common.crud.ChangementStatutRequest;
import com.airport.common.crud.CrudService;
import com.airport.common.crud.Indicateur;
import com.airport.common.exception.BusinessRuleException;
import com.airport.common.util.CurrentUser;
import com.airport.common.util.Enums;
import com.airport.common.util.Textes;
import com.airport.communication.entity.NotificationAms;
import com.airport.communication.service.CommunicationServices.NotificationService;
import com.airport.maintenance.dto.MaintenanceDto.ActionIncidentResponse;
import com.airport.maintenance.dto.MaintenanceDto.CategorieRequest;
import com.airport.maintenance.dto.MaintenanceDto.CategorieResponse;
import com.airport.maintenance.dto.MaintenanceDto.CommentaireRequest;
import com.airport.maintenance.dto.MaintenanceDto.IncidentRequest;
import com.airport.maintenance.dto.MaintenanceDto.IncidentResponse;
import com.airport.maintenance.entity.ActionIncident;
import com.airport.maintenance.entity.CategorieIncident;
import com.airport.maintenance.entity.Equipement;
import com.airport.maintenance.entity.Gravite;
import com.airport.maintenance.entity.Incident;
import com.airport.maintenance.repository.ActionIncidentRepository;
import com.airport.maintenance.repository.CategorieIncidentRepository;
import com.airport.maintenance.repository.EquipementRepository;
import com.airport.maintenance.repository.IncidentRepository;
import com.airport.maintenance.repository.OrdreTravailRepository;
import com.airport.operations.repository.TerminalRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Incident categories, incidents (declaration, handling, history) and the incidents dashboard. */
public final class IncidentServices {

    private IncidentServices() {
    }

    @Service
    public static class CategorieService extends CrudService<CategorieIncident, CategorieRequest, CategorieResponse> {
        private final CategorieIncidentRepository repository;

        public CategorieService(CategorieIncidentRepository repository) {
            this.repository = repository;
        }

        @Override protected JpaRepository<CategorieIncident, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Catégorie d'incident"; }
        @Override protected CategorieIncident newEntity() { return new CategorieIncident(); }
        @Override protected Sort sort() { return Sort.by("libelle"); }

        @Override
        protected void apply(CategorieRequest request, CategorieIncident categorie) {
            String code = Textes.majuscules(request.code());
            repository.findByCode(code)
                    .filter(autre -> !Objects.equals(autre.getId(), categorie.getId()))
                    .ifPresent(autre -> {
                        throw new BusinessRuleException("La catégorie " + code + " existe déjà.");
                    });
            categorie.setCode(code);
            categorie.setLibelle(request.libelle().trim());
            categorie.setGraviteDefaut(Enums.required(Gravite.class, request.graviteDefaut(), "Gravité"));
            categorie.setDelaiResolutionHeures(request.delaiResolutionHeures());
        }

        @Override
        protected CategorieResponse toResponse(CategorieIncident entity) {
            return CategorieResponse.from(entity);
        }
    }

    /**
     * Incidents. Rules:
     *  - reference INC-YYYY-NNNNN; declared by the logged-in user; severity = the category's by default;
     *  - a major or critical incident on an equipment in service puts it EN_PANNE;
     *  - a critical incident notifies the TECHNICIEN role;
     *  - status: DECLARE -> EN_COURS -> RESOLU -> CLOS, RESOLU -> EN_COURS (reopening),
     *    DECLARE / EN_COURS -> ANNULE; resolution, reopening and cancellation need a comment;
     *    closing needs every work order of the incident finished or cancelled;
     *  - every step is logged in action_incident; an incident is never deleted (it is cancelled).
     */
    @Service
    public static class IncidentService extends CrudService<Incident, IncidentRequest, IncidentResponse> {
        private static final Map<Incident.Statut, Set<Incident.Statut>> TRANSITIONS = Map.of(
                Incident.Statut.DECLARE, EnumSet.of(Incident.Statut.EN_COURS, Incident.Statut.ANNULE),
                Incident.Statut.EN_COURS, EnumSet.of(Incident.Statut.RESOLU, Incident.Statut.ANNULE),
                Incident.Statut.RESOLU, EnumSet.of(Incident.Statut.CLOS, Incident.Statut.EN_COURS),
                Incident.Statut.CLOS, EnumSet.noneOf(Incident.Statut.class),
                Incident.Statut.ANNULE, EnumSet.noneOf(Incident.Statut.class));

        private final IncidentRepository repository;
        private final CategorieIncidentRepository categorieRepository;
        private final EquipementRepository equipementRepository;
        private final TerminalRepository terminalRepository;
        private final ActionIncidentRepository actionRepository;
        private final OrdreTravailRepository ordreRepository;
        private final NotificationService notificationService;
        private final Clock clock;

        public IncidentService(IncidentRepository repository, CategorieIncidentRepository categorieRepository,
                               EquipementRepository equipementRepository, TerminalRepository terminalRepository,
                               ActionIncidentRepository actionRepository, OrdreTravailRepository ordreRepository,
                               NotificationService notificationService, Clock clock) {
            this.repository = repository;
            this.categorieRepository = categorieRepository;
            this.equipementRepository = equipementRepository;
            this.terminalRepository = terminalRepository;
            this.actionRepository = actionRepository;
            this.ordreRepository = ordreRepository;
            this.notificationService = notificationService;
            this.clock = clock;
        }

        @Override protected JpaRepository<Incident, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Incident"; }
        @Override protected Incident newEntity() { return new Incident(); }
        @Override protected Sort sort() { return Sort.by(Sort.Direction.DESC, "dateDeclaration"); }

        /** Filters: ?statut=, ?gravite=, ?ouverts=true, ?enRetard=true, ?equipementId=. */
        @Override
        protected List<Incident> search(Map<String, String> filters) {
            String statut = filter(filters, "statut");
            String gravite = filter(filters, "gravite");
            boolean ouverts = "true".equals(filter(filters, "ouverts"));
            boolean enRetard = "true".equals(filter(filters, "enRetard"));
            Long equipementId = filterLong(filters, "equipementId");
            LocalDateTime maintenant = LocalDateTime.now(clock);
            return repository.findAll(sort()).stream()
                    .filter(i -> statut == null || i.getStatut().name().equals(statut))
                    .filter(i -> gravite == null || i.getGravite().name().equals(gravite))
                    .filter(i -> !ouverts || i.estOuvert())
                    .filter(i -> !enRetard || i.estEnRetard(maintenant))
                    .filter(i -> equipementId == null || (i.getEquipement() != null
                            && Objects.equals(i.getEquipement().getId(), equipementId)))
                    .toList();
        }

        /** The incidents declared by the logged-in user. */
        public List<IncidentResponse> mesDeclarations() {
            return repository.findByDeclareParOrderByDateDeclarationDesc(CurrentUser.email()).stream()
                    .map(this::toResponse).toList();
        }

        @Override
        @Transactional
        public IncidentResponse create(IncidentRequest request) {
            Incident incident = new Incident();
            apply(request, incident);
            LocalDateTime maintenant = LocalDateTime.now(clock);
            String prefixe = "INC-" + maintenant.getYear() + "-";
            incident.setReference(prefixe + String.format("%05d", repository.countByReferenceStartingWith(prefixe) + 1));
            incident.setDeclarePar(CurrentUser.email());
            incident.setDateDeclaration(maintenant);
            incident.setStatut(Incident.Statut.DECLARE);
            repository.save(incident);
            journaliser(incident, ActionIncident.Type.DECLARATION, "Incident déclaré (" + incident.getGravite() + ")");

            Equipement equipement = incident.getEquipement();
            if (equipement != null && incident.getGravite() != Gravite.MINEURE
                    && equipement.getStatut() == Equipement.Statut.EN_SERVICE) {
                equipement.setStatut(Equipement.Statut.EN_PANNE);
            }
            if (incident.getGravite() == Gravite.CRITIQUE) {
                notificationService.notifier("Incident critique " + incident.getReference(),
                        incident.getTitre() + (incident.getLocalisation() != null ? " — " + incident.getLocalisation() : ""),
                        NotificationAms.Categorie.MAINTENANCE, "TECHNICIEN");
            }
            return toResponse(incident);
        }

        @Override
        protected void apply(IncidentRequest request, Incident incident) {
            if (incident.getId() != null && !incident.estOuvert()) {
                throw new BusinessRuleException("Un incident " + incident.getStatut() + " ne se modifie plus.");
            }
            CategorieIncident categorie = trouver(categorieRepository, request.categorieId(), "Catégorie d'incident");
            Gravite gravite = Enums.parse(Gravite.class, request.gravite(), "Gravité");
            incident.setTitre(request.titre().trim());
            incident.setDescription(request.description().trim());
            incident.setCategorie(categorie);
            incident.setGravite(gravite != null ? gravite : categorie.getGraviteDefaut());
            incident.setEquipement(trouver(equipementRepository, request.equipementId(), "Équipement"));
            incident.setTerminal(trouver(terminalRepository, request.terminalId(), "Terminal"));
            incident.setLocalisation(Textes.nettoyer(request.localisation()));
        }

        /** POST /api/incidents/{id}/statut */
        @Transactional
        public IncidentResponse changerStatut(Long id, ChangementStatutRequest request) {
            Incident incident = findEntity(id);
            Incident.Statut cible = Enums.required(Incident.Statut.class, request.statut(), "Statut");
            if (!TRANSITIONS.get(incident.getStatut()).contains(cible)) {
                throw new BusinessRuleException("Un incident " + incident.getStatut() + " ne peut pas passer à " + cible + ".");
            }
            String commentaire = Textes.nettoyer(request.commentaire());
            boolean reouverture = incident.getStatut() == Incident.Statut.RESOLU && cible == Incident.Statut.EN_COURS;
            if ((cible == Incident.Statut.RESOLU || cible == Incident.Statut.ANNULE || reouverture) && commentaire == null) {
                throw new BusinessRuleException("Un commentaire est obligatoire pour cette étape.");
            }
            LocalDateTime maintenant = LocalDateTime.now(clock);
            ActionIncident.Type type;
            switch (cible) {
                case EN_COURS -> {
                    type = reouverture ? ActionIncident.Type.REOUVERTURE : ActionIncident.Type.PRISE_EN_CHARGE;
                    incident.setDateResolution(null);
                }
                case RESOLU -> {
                    type = ActionIncident.Type.RESOLUTION;
                    incident.setDateResolution(maintenant);
                }
                case CLOS -> {
                    boolean ordreOuvert = ordreRepository.findByIncidentId(id).stream().anyMatch(o -> o.estOuvert());
                    if (ordreOuvert) {
                        throw new BusinessRuleException("Un ordre de travail de cet incident n'est pas terminé.");
                    }
                    type = ActionIncident.Type.CLOTURE;
                    incident.setDateCloture(maintenant);
                }
                default -> type = ActionIncident.Type.ANNULATION;
            }
            incident.setStatut(cible);
            journaliser(incident, type, commentaire);
            return toResponse(incident);
        }

        /** POST /api/incidents/{id}/commentaires */
        @Transactional
        public ActionIncidentResponse commenter(Long id, CommentaireRequest request) {
            Incident incident = findEntity(id);
            return ActionIncidentResponse.from(journaliser(incident, ActionIncident.Type.COMMENTAIRE,
                    request.commentaire().trim()));
        }

        /** GET /api/incidents/actions?incidentId= : history of one incident (or of all). */
        public List<ActionIncidentResponse> historique(Long incidentId) {
            List<ActionIncident> actions = incidentId != null
                    ? actionRepository.findByIncidentIdOrderByDateActionAscIdAsc(incidentId)
                    : actionRepository.findAll(Sort.by(Sort.Direction.DESC, "dateAction", "id"));
            return actions.stream().map(ActionIncidentResponse::from).toList();
        }

        private ActionIncident journaliser(Incident incident, ActionIncident.Type type, String description) {
            ActionIncident action = new ActionIncident();
            action.setIncident(incident);
            action.setTypeAction(type);
            action.setDescription(description);
            action.setAuteur(CurrentUser.email());
            action.setDateAction(LocalDateTime.now(clock));
            return actionRepository.save(action);
        }

        @Override
        protected void beforeDelete(Incident incident) {
            throw new BusinessRuleException("Un incident ne se supprime pas : annulez-le.");
        }

        @Override
        protected IncidentResponse toResponse(Incident entity) {
            return IncidentResponse.from(entity, LocalDateTime.now(clock));
        }
    }

    /** GET /api/incidents/tableau-de-bord */
    @Service
    @Transactional(readOnly = true)
    public static class IncidentDashboardService {
        private final IncidentRepository repository;
        private final Clock clock;

        public IncidentDashboardService(IncidentRepository repository, Clock clock) {
            this.repository = repository;
            this.clock = clock;
        }

        public List<Indicateur> indicateurs() {
            LocalDateTime maintenant = LocalDateTime.now(clock);
            LocalDateTime il30Jours = maintenant.minusDays(30);
            List<Incident> incidents = repository.findAll();
            long ouverts = incidents.stream().filter(Incident::estOuvert).count();
            long critiques = incidents.stream()
                    .filter(i -> i.estOuvert() && i.getGravite() == Gravite.CRITIQUE).count();
            long enRetard = incidents.stream().filter(i -> i.estEnRetard(maintenant)).count();
            List<Incident> resolus = incidents.stream()
                    .filter(i -> i.getDateResolution() != null && i.getDateResolution().isAfter(il30Jours)).toList();
            String moyenne = resolus.isEmpty() ? "—" : String.format("%.1f h", resolus.stream()
                    .mapToLong(i -> Duration.between(i.getDateDeclaration(), i.getDateResolution()).toMinutes())
                    .average().orElse(0) / 60.0);
            return List.of(
                    Indicateur.of("Incidents ouverts", ouverts, "déclarés ou en cours", ouverts > 0 ? "warning" : "success"),
                    Indicateur.of("Critiques ouverts", critiques, "gravité critique", critiques > 0 ? "danger" : "success"),
                    Indicateur.of("Hors délai", enRetard, "délai de résolution dépassé", enRetard > 0 ? "danger" : "success"),
                    Indicateur.of("Résolus (30 j)", resolus.size(), "incidents résolus", "info"),
                    Indicateur.of("Temps moyen", moyenne, "de résolution (30 j)", "neutral"));
        }
    }
}
