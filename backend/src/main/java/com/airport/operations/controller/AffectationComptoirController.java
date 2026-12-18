package com.airport.operations.controller;

import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.operations.dto.AffectationDto.VolRessourceRequest;
import com.airport.operations.dto.AffectationDto.VolRessourceResponse;
import com.airport.operations.service.AffectationComptoirService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Affectations des comptoirs : GET/POST /api/operations/affectations-comptoirs, GET/PUT/DELETE /api/operations/affectations-comptoirs/{id} (see CrudController). */
@RestController
@RequestMapping("/api/operations/affectations-comptoirs")
public class AffectationComptoirController extends CrudController<VolRessourceRequest, VolRessourceResponse> {

    private final AffectationComptoirService service;

    public AffectationComptoirController(AffectationComptoirService service) {
        this.service = service;
    }

    @Override
    protected CrudService<?, VolRessourceRequest, VolRessourceResponse> service() {
        return service;
    }
}
