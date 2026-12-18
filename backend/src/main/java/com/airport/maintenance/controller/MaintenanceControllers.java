package com.airport.maintenance.controller;

import com.airport.common.crud.ChangementStatutRequest;
import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.common.crud.Indicateur;
import com.airport.maintenance.dto.MaintenanceDto;
import com.airport.maintenance.service.IncidentServices;
import com.airport.maintenance.service.InspectionServices;
import com.airport.maintenance.service.MaintenanceServices;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Maintenance under /api/maintenance (MAINTENANCE_LIRE / MAINTENANCE_GERER) and incidents under
 * /api/incidents (INCIDENTS_LIRE to read, INCIDENTS_DECLARER to declare, INCIDENTS_GERER to handle).
 */
public final class MaintenanceControllers {

    private MaintenanceControllers() {
    }

    // ===================== maintenance =====================

    @RestController
    @RequestMapping("/api/maintenance/equipements")
    public static class EquipementController
            extends CrudController<MaintenanceDto.EquipementRequest, MaintenanceDto.EquipementResponse> {
        private final MaintenanceServices.EquipementService service;
        public EquipementController(MaintenanceServices.EquipementService service) { this.service = service; }
        @Override
        protected CrudService<?, MaintenanceDto.EquipementRequest, MaintenanceDto.EquipementResponse> service() {
            return service;
        }
    }

    @RestController
    @RequestMapping("/api/maintenance/plans")
    public static class PlanController extends CrudController<MaintenanceDto.PlanRequest, MaintenanceDto.PlanResponse> {
        private final MaintenanceServices.PlanService service;
        public PlanController(MaintenanceServices.PlanService service) { this.service = service; }
        @Override
        protected CrudService<?, MaintenanceDto.PlanRequest, MaintenanceDto.PlanResponse> service() { return service; }

        /** Creates the preventive work orders of the plans due within 7 days. */
        @PostMapping("/generation")
        public List<MaintenanceDto.OrdreResponse> generer() {
            return service.generer();
        }
    }

    @RestController
    @RequestMapping("/api/maintenance/ordres")
    public static class OrdreController extends CrudController<MaintenanceDto.OrdreRequest, MaintenanceDto.OrdreResponse> {
        private final MaintenanceServices.OrdreService service;
        public OrdreController(MaintenanceServices.OrdreService service) { this.service = service; }
        @Override
        protected CrudService<?, MaintenanceDto.OrdreRequest, MaintenanceDto.OrdreResponse> service() { return service; }

        @PostMapping("/{id}/statut")
        public MaintenanceDto.OrdreResponse changerStatut(@PathVariable Long id,
                                                          @Valid @RequestBody ChangementStatutRequest request) {
            return service.changerStatut(id, request);
        }
    }

    @RestController
    @RequestMapping("/api/maintenance/interventions")
    public static class InterventionController
            extends CrudController<MaintenanceDto.InterventionRequest, MaintenanceDto.InterventionResponse> {
        private final MaintenanceServices.InterventionService service;
        public InterventionController(MaintenanceServices.InterventionService service) { this.service = service; }
        @Override
        protected CrudService<?, MaintenanceDto.InterventionRequest, MaintenanceDto.InterventionResponse> service() {
            return service;
        }
    }

    @RestController
    @RequestMapping("/api/maintenance/pieces")
    public static class PieceController extends CrudController<MaintenanceDto.PieceRequest, MaintenanceDto.PieceResponse> {
        private final MaintenanceServices.PieceService service;
        public PieceController(MaintenanceServices.PieceService service) { this.service = service; }
        @Override
        protected CrudService<?, MaintenanceDto.PieceRequest, MaintenanceDto.PieceResponse> service() { return service; }
    }

    @RestController
    @RequestMapping("/api/maintenance/inspections")
    public static class InspectionController
            extends CrudController<MaintenanceDto.InspectionRequest, MaintenanceDto.InspectionResponse> {
        private final InspectionServices.InspectionService service;
        public InspectionController(InspectionServices.InspectionService service) { this.service = service; }
        @Override
        protected CrudService<?, MaintenanceDto.InspectionRequest, MaintenanceDto.InspectionResponse> service() {
            return service;
        }

        @PostMapping("/{id}/statut")
        public MaintenanceDto.InspectionResponse changerStatut(@PathVariable Long id,
                                                               @Valid @RequestBody ChangementStatutRequest request) {
            return service.changerStatut(id, request);
        }
    }

    @RestController
    @RequestMapping("/api/maintenance/constats")
    public static class ConstatController
            extends CrudController<MaintenanceDto.ConstatRequest, MaintenanceDto.ConstatResponse> {
        private final InspectionServices.ConstatService service;
        public ConstatController(InspectionServices.ConstatService service) { this.service = service; }
        @Override
        protected CrudService<?, MaintenanceDto.ConstatRequest, MaintenanceDto.ConstatResponse> service() {
            return service;
        }
    }

    @RestController
    @RequestMapping("/api/maintenance/actions-correctives")
    public static class ActionCorrectiveController
            extends CrudController<MaintenanceDto.ActionCorrectiveRequest, MaintenanceDto.ActionCorrectiveResponse> {
        private final InspectionServices.ActionCorrectiveService service;
        public ActionCorrectiveController(InspectionServices.ActionCorrectiveService service) { this.service = service; }
        @Override
        protected CrudService<?, MaintenanceDto.ActionCorrectiveRequest, MaintenanceDto.ActionCorrectiveResponse>
                service() {
            return service;
        }

        @PostMapping("/{id}/statut")
        public MaintenanceDto.ActionCorrectiveResponse changerStatut(@PathVariable Long id,
                                                                     @Valid @RequestBody ChangementStatutRequest request) {
            return service.changerStatut(id, request);
        }
    }

    @RestController
    @RequestMapping("/api/maintenance/exercices")
    public static class ExerciceController
            extends CrudController<MaintenanceDto.ExerciceRequest, MaintenanceDto.ExerciceResponse> {
        private final InspectionServices.ExerciceService service;
        public ExerciceController(InspectionServices.ExerciceService service) { this.service = service; }
        @Override
        protected CrudService<?, MaintenanceDto.ExerciceRequest, MaintenanceDto.ExerciceResponse> service() {
            return service;
        }

        @PostMapping("/{id}/bilan")
        public MaintenanceDto.ExerciceResponse bilan(@PathVariable Long id,
                                                     @Valid @RequestBody MaintenanceDto.BilanRequest request) {
            return service.bilan(id, request);
        }
    }

    @RestController
    @RequestMapping("/api/maintenance/participants")
    public static class ParticipantController
            extends CrudController<MaintenanceDto.ParticipantRequest, MaintenanceDto.ParticipantResponse> {
        private final InspectionServices.ParticipantService service;
        public ParticipantController(InspectionServices.ParticipantService service) { this.service = service; }
        @Override
        protected CrudService<?, MaintenanceDto.ParticipantRequest, MaintenanceDto.ParticipantResponse> service() {
            return service;
        }
    }

    @RestController
    @RequestMapping("/api/maintenance")
    public static class MaintenanceController {
        private final InspectionServices.MaintenanceDashboardService dashboardService;
        private final com.airport.rh.repository.EmployeRepository employeRepository;

        public MaintenanceController(InspectionServices.MaintenanceDashboardService dashboardService,
                                     com.airport.rh.repository.EmployeRepository employeRepository) {
            this.dashboardService = dashboardService;
            this.employeRepository = employeRepository;
        }

        /** Active staff (name and department only) for the technician and drill participant choices. */
        @GetMapping("/personnel")
        @org.springframework.transaction.annotation.Transactional(readOnly = true)
        public List<MaintenanceDto.PersonnelResponse> personnel() {
            return employeRepository.findAll(org.springframework.data.domain.Sort.by("nom", "prenom")).stream()
                    .filter(e -> e.getStatut() == com.airport.rh.entity.Employe.Statut.ACTIF)
                    .map(MaintenanceDto.PersonnelResponse::from)
                    .toList();
        }

        @GetMapping("/tableau-de-bord")
        public List<Indicateur> tableauDeBord() {
            return dashboardService.indicateurs();
        }
    }

    // ===================== incidents =====================

    @RestController
    @RequestMapping("/api/incidents/categories")
    public static class CategorieController
            extends CrudController<MaintenanceDto.CategorieRequest, MaintenanceDto.CategorieResponse> {
        private final IncidentServices.CategorieService service;
        public CategorieController(IncidentServices.CategorieService service) { this.service = service; }
        @Override
        protected CrudService<?, MaintenanceDto.CategorieRequest, MaintenanceDto.CategorieResponse> service() {
            return service;
        }
    }

    /** GET/PUT/DELETE as usual; POST /api/incidents = declaration (INCIDENTS_DECLARER). */
    @RestController
    @RequestMapping("/api/incidents")
    public static class IncidentController
            extends CrudController<MaintenanceDto.IncidentRequest, MaintenanceDto.IncidentResponse> {
        private final IncidentServices.IncidentService service;
        private final IncidentServices.IncidentDashboardService dashboardService;

        public IncidentController(IncidentServices.IncidentService service,
                                  IncidentServices.IncidentDashboardService dashboardService) {
            this.service = service;
            this.dashboardService = dashboardService;
        }

        @Override
        protected CrudService<?, MaintenanceDto.IncidentRequest, MaintenanceDto.IncidentResponse> service() {
            return service;
        }

        /** The incidents declared by the logged-in user (page "Signaler un incident"). */
        @GetMapping("/mes-declarations")
        public List<MaintenanceDto.IncidentResponse> mesDeclarations() {
            return service.mesDeclarations();
        }

        @PostMapping("/mes-declarations")
        @ResponseStatus(HttpStatus.CREATED)
        public MaintenanceDto.IncidentResponse declarer(@Valid @RequestBody MaintenanceDto.IncidentRequest request) {
            return service.create(request);
        }

        @PostMapping("/{id}/statut")
        public MaintenanceDto.IncidentResponse changerStatut(@PathVariable Long id,
                                                             @Valid @RequestBody ChangementStatutRequest request) {
            return service.changerStatut(id, request);
        }

        @PostMapping("/{id}/commentaires")
        @ResponseStatus(HttpStatus.CREATED)
        public MaintenanceDto.ActionIncidentResponse commenter(@PathVariable Long id,
                                                               @Valid @RequestBody MaintenanceDto.CommentaireRequest request) {
            return service.commenter(id, request);
        }

        @GetMapping("/actions")
        public List<MaintenanceDto.ActionIncidentResponse> historique(@RequestParam(required = false) Long incidentId) {
            return service.historique(incidentId);
        }

        @GetMapping("/tableau-de-bord")
        public List<Indicateur> tableauDeBord() {
            return dashboardService.indicateurs();
        }
    }
}
