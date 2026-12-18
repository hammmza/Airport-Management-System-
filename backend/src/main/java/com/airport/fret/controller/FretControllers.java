package com.airport.fret.controller;

import com.airport.common.crud.ChangementStatutRequest;
import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.common.crud.Indicateur;
import com.airport.fret.dto.FretDto;
import com.airport.fret.service.FretServices;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Freight controllers, under /api/fret (permissions FRET_LIRE / FRET_GERER). */
public final class FretControllers {

    private FretControllers() {
    }

    @RestController
    @RequestMapping("/api/fret/expeditions")
    public static class ExpeditionController
            extends CrudController<FretDto.ExpeditionRequest, FretDto.ExpeditionResponse> {
        private final FretServices.ExpeditionService service;
        public ExpeditionController(FretServices.ExpeditionService service) { this.service = service; }
        @Override protected CrudService<?, FretDto.ExpeditionRequest, FretDto.ExpeditionResponse> service() {
            return service;
        }

        @PostMapping("/{id}/statut")
        public FretDto.ExpeditionResponse changerStatut(@PathVariable Long id,
                                                       @Valid @RequestBody FretDto.StatutRequest request) {
            return service.changerStatut(id, request);
        }
    }

    @RestController
    @RequestMapping("/api/fret/taches")
    public static class TacheFretController extends CrudController<FretDto.TacheRequest, FretDto.TacheResponse> {
        private final FretServices.TacheFretService service;
        public TacheFretController(FretServices.TacheFretService service) { this.service = service; }
        @Override protected CrudService<?, FretDto.TacheRequest, FretDto.TacheResponse> service() {
            return service;
        }

        @PostMapping("/{id}/statut")
        public FretDto.TacheResponse changerStatut(@PathVariable Long id,
                                                  @Valid @RequestBody ChangementStatutRequest request) {
            return service.changerStatut(id, request);
        }
    }

    @RestController
    @RequestMapping("/api/fret")
    public static class FretController {
        private final FretServices.ExpeditionService expeditionService;
        private final FretServices.FretDashboardService dashboardService;

        public FretController(FretServices.ExpeditionService expeditionService,
                              FretServices.FretDashboardService dashboardService) {
            this.expeditionService = expeditionService;
            this.dashboardService = dashboardService;
        }

        @GetMapping("/historique")
        public List<FretDto.HistoriqueResponse> historique(@RequestParam(required = false) Long expeditionId) {
            return expeditionService.historique(expeditionId);
        }

        @GetMapping("/tableau-de-bord")
        public List<Indicateur> tableauDeBord() {
            return dashboardService.indicateurs();
        }
    }
}
