package com.airport.facturation.controller;

import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.common.crud.Indicateur;
import com.airport.facturation.dto.BudgetDto;
import com.airport.facturation.dto.FacturationDto;
import com.airport.facturation.service.BudgetServices;
import com.airport.facturation.service.CommercialServices;
import com.airport.facturation.service.FactureDetailServices;
import com.airport.facturation.service.FactureService;
import com.airport.facturation.service.FinanceDashboardService;
import com.airport.rh.repository.DepartementRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controllers of the billing module, under /api/facturation
 * (permissions FACTURATION_LIRE / FACTURATION_GERER). Standard CRUD from CrudController.
 */
public final class FacturationControllers {

    private FacturationControllers() {
    }

    @RestController
    @RequestMapping("/api/facturation/factures")
    public static class FactureController
            extends CrudController<FacturationDto.FactureRequest, FacturationDto.FactureResponse> {
        private final FactureService service;
        private final FactureDetailServices.ReglementService reglementService;
        private final FactureDetailServices.AvoirService avoirService;

        public FactureController(FactureService service, FactureDetailServices.ReglementService reglementService,
                                 FactureDetailServices.AvoirService avoirService) {
            this.service = service;
            this.reglementService = reglementService;
            this.avoirService = avoirService;
        }

        /** Shortcut of POST /reglements from the invoice list (the path id wins over the body). */
        @PostMapping("/{id}/reglements")
        @ResponseStatus(HttpStatus.CREATED)
        public FacturationDto.ReglementResponse encaisser(@PathVariable Long id,
                                                          @Valid @RequestBody FacturationDto.ReglementRequest request) {
            return reglementService.create(new FacturationDto.ReglementRequest(id, request.reference(),
                    request.dateReglement(), request.montant(), request.modeReglement()));
        }

        /** Shortcut of POST /avoirs from the invoice list. */
        @PostMapping("/{id}/avoirs")
        @ResponseStatus(HttpStatus.CREATED)
        public FacturationDto.AvoirResponse avoir(@PathVariable Long id,
                                                  @Valid @RequestBody FacturationDto.AvoirRequest request) {
            return avoirService.create(new FacturationDto.AvoirRequest(id, request.motif(), request.montantHt(),
                    request.tauxTva(), request.dateAvoir()));
        }
        @Override protected CrudService<?, FacturationDto.FactureRequest, FacturationDto.FactureResponse> service() {
            return service;
        }

        @PostMapping("/{id}/validation")
        public FacturationDto.FactureResponse valider(@PathVariable Long id) {
            return service.valider(id);
        }

        @PostMapping("/generation")
        @ResponseStatus(HttpStatus.CREATED)
        public FacturationDto.FactureResponse generer(@Valid @RequestBody FacturationDto.GenerationRequest request) {
            return service.genererDepuisPrestations(request.clientId());
        }
    }

    @RestController
    @RequestMapping("/api/facturation/lignes")
    public static class LigneFactureController
            extends CrudController<FacturationDto.LigneRequest, FacturationDto.LigneResponse> {
        private final FactureDetailServices.LigneFactureService service;
        public LigneFactureController(FactureDetailServices.LigneFactureService service) { this.service = service; }
        @Override protected CrudService<?, FacturationDto.LigneRequest, FacturationDto.LigneResponse> service() {
            return service;
        }
    }

    @RestController
    @RequestMapping("/api/facturation/reglements")
    public static class ReglementController
            extends CrudController<FacturationDto.ReglementRequest, FacturationDto.ReglementResponse> {
        private final FactureDetailServices.ReglementService service;
        public ReglementController(FactureDetailServices.ReglementService service) { this.service = service; }
        @Override
        protected CrudService<?, FacturationDto.ReglementRequest, FacturationDto.ReglementResponse> service() {
            return service;
        }
    }

    @RestController
    @RequestMapping("/api/facturation/avoirs")
    public static class AvoirController
            extends CrudController<FacturationDto.AvoirRequest, FacturationDto.AvoirResponse> {
        private final FactureDetailServices.AvoirService service;
        public AvoirController(FactureDetailServices.AvoirService service) { this.service = service; }
        @Override protected CrudService<?, FacturationDto.AvoirRequest, FacturationDto.AvoirResponse> service() {
            return service;
        }
    }

    @RestController
    @RequestMapping("/api/facturation/prestations")
    public static class PrestationController
            extends CrudController<FacturationDto.PrestationRequest, FacturationDto.PrestationResponse> {
        private final CommercialServices.PrestationService service;
        private final FactureService factureService;

        public PrestationController(CommercialServices.PrestationService service, FactureService factureService) {
            this.service = service;
            this.factureService = factureService;
        }

        @Override
        protected CrudService<?, FacturationDto.PrestationRequest, FacturationDto.PrestationResponse> service() {
            return service;
        }

        /** Invoices every pending service of this service's customer (one draft invoice). */
        @PostMapping("/{id}/facturation")
        @ResponseStatus(HttpStatus.CREATED)
        public FacturationDto.FactureResponse facturerClient(@PathVariable Long id) {
            return factureService.genererDepuisPrestations(service.findById(id).clientId());
        }
    }

    @RestController
    @RequestMapping("/api/facturation/clients")
    public static class ClientController
            extends CrudController<FacturationDto.ClientRequest, FacturationDto.ClientResponse> {
        private final CommercialServices.ClientService service;
        public ClientController(CommercialServices.ClientService service) { this.service = service; }
        @Override protected CrudService<?, FacturationDto.ClientRequest, FacturationDto.ClientResponse> service() {
            return service;
        }
    }

    @RestController
    @RequestMapping("/api/facturation/locaux")
    public static class LocalController
            extends CrudController<FacturationDto.LocalRequest, FacturationDto.LocalResponse> {
        private final CommercialServices.LocalService service;
        public LocalController(CommercialServices.LocalService service) { this.service = service; }
        @Override protected CrudService<?, FacturationDto.LocalRequest, FacturationDto.LocalResponse> service() {
            return service;
        }
    }

    @RestController
    @RequestMapping("/api/facturation/baremes")
    public static class BaremeController
            extends CrudController<FacturationDto.BaremeRequest, FacturationDto.BaremeResponse> {
        private final CommercialServices.BaremeService service;
        public BaremeController(CommercialServices.BaremeService service) { this.service = service; }
        @Override protected CrudService<?, FacturationDto.BaremeRequest, FacturationDto.BaremeResponse> service() {
            return service;
        }
    }

    @RestController
    @RequestMapping("/api/facturation/contrats")
    public static class ContratController
            extends CrudController<FacturationDto.ContratRequest, FacturationDto.ContratResponse> {
        private final CommercialServices.ContratService service;
        public ContratController(CommercialServices.ContratService service) { this.service = service; }
        @Override protected CrudService<?, FacturationDto.ContratRequest, FacturationDto.ContratResponse> service() {
            return service;
        }
    }

    @RestController
    @RequestMapping("/api/facturation/baux")
    public static class BailController extends CrudController<FacturationDto.BailRequest, FacturationDto.BailResponse> {
        private final CommercialServices.BailService service;
        public BailController(CommercialServices.BailService service) { this.service = service; }
        @Override protected CrudService<?, FacturationDto.BailRequest, FacturationDto.BailResponse> service() {
            return service;
        }
    }

    @RestController
    @RequestMapping("/api/facturation/rapports-ventes")
    public static class RapportVentesController
            extends CrudController<FacturationDto.RapportRequest, FacturationDto.RapportResponse> {
        private final CommercialServices.RapportVentesService service;
        public RapportVentesController(CommercialServices.RapportVentesService service) { this.service = service; }
        @Override protected CrudService<?, FacturationDto.RapportRequest, FacturationDto.RapportResponse> service() {
            return service;
        }

        @PostMapping("/{id}/facturation")
        public FacturationDto.FactureResponse facturer(@PathVariable Long id) {
            return service.facturer(id);
        }
    }

    @RestController
    @RequestMapping("/api/facturation/budgets")
    public static class BudgetController extends CrudController<BudgetDto.BudgetRequest, BudgetDto.BudgetResponse> {
        private final BudgetServices.BudgetService service;
        public BudgetController(BudgetServices.BudgetService service) { this.service = service; }
        @Override protected CrudService<?, BudgetDto.BudgetRequest, BudgetDto.BudgetResponse> service() {
            return service;
        }
    }

    @RestController
    @RequestMapping("/api/facturation/lignes-budget")
    public static class LigneBudgetController extends CrudController<BudgetDto.LigneRequest, BudgetDto.LigneResponse> {
        private final BudgetServices.LigneBudgetService service;
        public LigneBudgetController(BudgetServices.LigneBudgetService service) { this.service = service; }
        @Override protected CrudService<?, BudgetDto.LigneRequest, BudgetDto.LigneResponse> service() {
            return service;
        }
    }

    @RestController
    @RequestMapping("/api/facturation/depenses")
    public static class DepenseController
            extends CrudController<BudgetDto.DepenseRequest, BudgetDto.DepenseResponse> {
        private final BudgetServices.DepenseService service;
        public DepenseController(BudgetServices.DepenseService service) { this.service = service; }
        @Override protected CrudService<?, BudgetDto.DepenseRequest, BudgetDto.DepenseResponse> service() {
            return service;
        }
    }

    /** Department of the budget selects: id + code + name (read-only, no RH permission needed). */
    public record DepartementOption(Long id, String code, String nom) {
    }

    @RestController
    @RequestMapping("/api/facturation")
    public static class FinanceDashboardController {
        private final FinanceDashboardService service;
        private final DepartementRepository departementRepository;

        public FinanceDashboardController(FinanceDashboardService service,
                                          DepartementRepository departementRepository) {
            this.service = service;
            this.departementRepository = departementRepository;
        }

        @GetMapping("/tableau-de-bord")
        public List<Indicateur> tableauDeBord() {
            return service.indicateurs();
        }

        @GetMapping("/departements")
        public List<DepartementOption> departements() {
            return departementRepository.findAll(Sort.by("nom")).stream()
                    .map(d -> new DepartementOption(d.getId(), d.getCode(), d.getNom()))
                    .toList();
        }
    }
}
