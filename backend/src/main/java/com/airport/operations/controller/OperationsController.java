package com.airport.operations.controller;

import com.airport.common.crud.Indicateur;
import com.airport.operations.dto.VolAdminDto.MouvementResponse;
import com.airport.operations.service.OperationsDashboardService;
import com.airport.operations.service.VolAdminService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Read-only views of the operations module:
 *   GET /api/operations/tableau-de-bord      figures of the day
 *   GET /api/operations/mouvements?volId=3   flight history (written by VolAdminService)
 */
@RestController
@RequestMapping("/api/operations")
public class OperationsController {

    private final OperationsDashboardService dashboardService;
    private final VolAdminService volAdminService;

    public OperationsController(OperationsDashboardService dashboardService, VolAdminService volAdminService) {
        this.dashboardService = dashboardService;
        this.volAdminService = volAdminService;
    }

    @GetMapping("/tableau-de-bord")
    public List<Indicateur> tableauDeBord() {
        return dashboardService.indicateurs();
    }

    @GetMapping("/mouvements")
    public List<MouvementResponse> mouvements(@RequestParam(required = false) Long volId) {
        return volAdminService.mouvements(volId);
    }
}
