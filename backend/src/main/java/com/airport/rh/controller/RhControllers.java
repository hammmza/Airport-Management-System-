package com.airport.rh.controller;

import com.airport.common.crud.ChangementStatutRequest;
import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.common.crud.Indicateur;
import com.airport.rh.dto.RhDto;
import com.airport.rh.service.AccesServices;
import com.airport.rh.service.CompetenceServices;
import com.airport.rh.service.OrganisationServices;
import com.airport.rh.service.TempsServices;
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
import java.util.Map;

/** Human resources controllers, under /api/rh (permissions RH_LIRE / RH_GERER). */
public final class RhControllers {

    private RhControllers() {
    }

    @RestController
    @RequestMapping("/api/rh/departements")
    public static class DepartementController
            extends CrudController<RhDto.DepartementRequest, RhDto.DepartementResponse> {
        private final OrganisationServices.DepartementService service;
        public DepartementController(OrganisationServices.DepartementService service) { this.service = service; }
        @Override protected CrudService<?, RhDto.DepartementRequest, RhDto.DepartementResponse> service() { return service; }
    }

    @RestController
    @RequestMapping("/api/rh/postes")
    public static class PosteController extends CrudController<RhDto.PosteRequest, RhDto.PosteResponse> {
        private final OrganisationServices.PosteService service;
        public PosteController(OrganisationServices.PosteService service) { this.service = service; }
        @Override protected CrudService<?, RhDto.PosteRequest, RhDto.PosteResponse> service() { return service; }
    }

    @RestController
    @RequestMapping("/api/rh/employes")
    public static class EmployeController extends CrudController<RhDto.EmployeRequest, RhDto.EmployeResponse> {
        private final OrganisationServices.EmployeService service;
        public EmployeController(OrganisationServices.EmployeService service) { this.service = service; }
        @Override protected CrudService<?, RhDto.EmployeRequest, RhDto.EmployeResponse> service() { return service; }
    }

    @RestController
    @RequestMapping("/api/rh/contrats")
    public static class ContratController extends CrudController<RhDto.ContratRequest, RhDto.ContratResponse> {
        private final OrganisationServices.ContratEmployeService service;
        public ContratController(OrganisationServices.ContratEmployeService service) { this.service = service; }
        @Override protected CrudService<?, RhDto.ContratRequest, RhDto.ContratResponse> service() { return service; }
    }

    @RestController
    @RequestMapping("/api/rh/competences")
    public static class CompetenceController extends CrudController<RhDto.CompetenceRequest, RhDto.CompetenceResponse> {
        private final CompetenceServices.CompetenceService service;
        public CompetenceController(CompetenceServices.CompetenceService service) { this.service = service; }
        @Override protected CrudService<?, RhDto.CompetenceRequest, RhDto.CompetenceResponse> service() { return service; }
    }

    @RestController
    @RequestMapping("/api/rh/competences-employes")
    public static class EmployeCompetenceController
            extends CrudController<RhDto.EmployeCompetenceRequest, RhDto.EmployeCompetenceResponse> {
        private final CompetenceServices.EmployeCompetenceService service;
        public EmployeCompetenceController(CompetenceServices.EmployeCompetenceService service) { this.service = service; }
        @Override
        protected CrudService<?, RhDto.EmployeCompetenceRequest, RhDto.EmployeCompetenceResponse> service() {
            return service;
        }
    }

    @RestController
    @RequestMapping("/api/rh/formations")
    public static class FormationController extends CrudController<RhDto.FormationRequest, RhDto.FormationResponse> {
        private final CompetenceServices.FormationService service;
        public FormationController(CompetenceServices.FormationService service) { this.service = service; }
        @Override protected CrudService<?, RhDto.FormationRequest, RhDto.FormationResponse> service() { return service; }
    }

    @RestController
    @RequestMapping("/api/rh/inscriptions")
    public static class InscriptionController
            extends CrudController<RhDto.InscriptionRequest, RhDto.InscriptionResponse> {
        private final CompetenceServices.InscriptionService service;
        public InscriptionController(CompetenceServices.InscriptionService service) { this.service = service; }
        @Override protected CrudService<?, RhDto.InscriptionRequest, RhDto.InscriptionResponse> service() { return service; }

        @PostMapping("/{id}/statut")
        public RhDto.InscriptionResponse changerStatut(@PathVariable Long id,
                                                       @Valid @RequestBody ChangementStatutRequest request) {
            return service.changerStatut(id, request);
        }
    }

    @RestController
    @RequestMapping("/api/rh/plannings")
    public static class PlanningController extends CrudController<RhDto.PlanningRequest, RhDto.PlanningResponse> {
        private final TempsServices.PlanningService service;
        public PlanningController(TempsServices.PlanningService service) { this.service = service; }
        @Override protected CrudService<?, RhDto.PlanningRequest, RhDto.PlanningResponse> service() { return service; }
    }

    @RestController
    @RequestMapping("/api/rh/affectations")
    public static class AffectationController
            extends CrudController<RhDto.AffectationRequest, RhDto.AffectationResponse> {
        private final TempsServices.AffectationService service;
        public AffectationController(TempsServices.AffectationService service) { this.service = service; }
        @Override protected CrudService<?, RhDto.AffectationRequest, RhDto.AffectationResponse> service() { return service; }
    }

    /** Time clock: GET list, POST arrival, POST {id}/sortie departure. */
    @RestController
    @RequestMapping("/api/rh/pointages")
    public static class PointageController {
        private final TempsServices.PointageService service;
        public PointageController(TempsServices.PointageService service) { this.service = service; }

        @GetMapping
        public List<RhDto.PointageResponse> findAll(@RequestParam Map<String, String> filters) {
            return service.findAll(filters);
        }

        @PostMapping
        @ResponseStatus(HttpStatus.CREATED)
        public RhDto.PointageResponse entree(@Valid @RequestBody RhDto.PointageEntreeRequest request) {
            return service.entree(request);
        }

        @PostMapping("/{id}/sortie")
        public RhDto.PointageResponse sortie(@PathVariable Long id,
                                             @RequestBody(required = false) RhDto.PointageSortieRequest request) {
            return service.sortie(id, request);
        }
    }

    @RestController
    @RequestMapping("/api/rh/conges")
    public static class CongeController extends CrudController<RhDto.CongeRequest, RhDto.CongeResponse> {
        private final TempsServices.CongeService service;
        public CongeController(TempsServices.CongeService service) { this.service = service; }
        @Override protected CrudService<?, RhDto.CongeRequest, RhDto.CongeResponse> service() { return service; }

        @PostMapping("/{id}/decision")
        public RhDto.CongeResponse decider(@PathVariable Long id, @Valid @RequestBody RhDto.DecisionRequest request) {
            return service.decider(id, request);
        }

        @PostMapping("/{id}/annulation")
        public RhDto.CongeResponse annuler(@PathVariable Long id) {
            return service.annuler(id);
        }
    }

    @RestController
    @RequestMapping("/api/rh/zones")
    public static class ZoneController extends CrudController<RhDto.ZoneRequest, RhDto.ZoneResponse> {
        private final AccesServices.ZoneService service;
        public ZoneController(AccesServices.ZoneService service) { this.service = service; }
        @Override protected CrudService<?, RhDto.ZoneRequest, RhDto.ZoneResponse> service() { return service; }
    }

    @RestController
    @RequestMapping("/api/rh/badges")
    public static class BadgeController extends CrudController<RhDto.BadgeRequest, RhDto.BadgeResponse> {
        private final AccesServices.BadgeService service;
        public BadgeController(AccesServices.BadgeService service) { this.service = service; }
        @Override protected CrudService<?, RhDto.BadgeRequest, RhDto.BadgeResponse> service() { return service; }
    }

    @RestController
    @RequestMapping("/api/rh/autorisations")
    public static class AutorisationController
            extends CrudController<RhDto.AutorisationRequest, RhDto.AutorisationResponse> {
        private final AccesServices.AutorisationService service;
        public AutorisationController(AccesServices.AutorisationService service) { this.service = service; }
        @Override protected CrudService<?, RhDto.AutorisationRequest, RhDto.AutorisationResponse> service() { return service; }
    }

    @RestController
    @RequestMapping("/api/rh")
    public static class RhController {
        private final AccesServices.ControleAccesService controleService;
        private final AccesServices.RhDashboardService dashboardService;
        private final TempsServices.CongeService congeService;

        public RhController(AccesServices.ControleAccesService controleService,
                            AccesServices.RhDashboardService dashboardService, TempsServices.CongeService congeService) {
            this.controleService = controleService;
            this.dashboardService = dashboardService;
            this.congeService = congeService;
        }

        /** Latest badge reads (same list as /api/admin/journal/acces, for the HR screen). */
        @GetMapping("/acces/controle")
        public List<RhDto.JournalAccesResponse> lectures(@RequestParam Map<String, String> filters) {
            return controleService.journal(filters);
        }

        /** Badge reader simulation: the result (AUTORISE / REFUSE) is logged in any case. */
        @PostMapping("/acces/controle")
        @ResponseStatus(HttpStatus.CREATED)
        public RhDto.JournalAccesResponse controler(@Valid @RequestBody RhDto.ControleAccesRequest request) {
            return controleService.controler(request);
        }

        @GetMapping("/decisions-conges")
        public List<RhDto.DecisionResponse> decisions() {
            return congeService.decisions();
        }

        @GetMapping("/tableau-de-bord")
        public List<Indicateur> tableauDeBord() {
            return dashboardService.indicateurs();
        }
    }
}
