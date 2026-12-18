package com.airport.operations.controller;

import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.operations.dto.AffectationDto.VolRessourceRequest;
import com.airport.operations.dto.AffectationDto.VolRessourceResponse;
import com.airport.operations.service.AffectationPorteService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Affectations des portes : GET/POST /api/operations/affectations-portes, GET/PUT/DELETE /api/operations/affectations-portes/{id} (see CrudController). */
@RestController
@RequestMapping("/api/operations/affectations-portes")
public class AffectationPorteController extends CrudController<VolRessourceRequest, VolRessourceResponse> {

    private final AffectationPorteService service;

    public AffectationPorteController(AffectationPorteService service) {
        this.service = service;
    }

    @Override
    protected CrudService<?, VolRessourceRequest, VolRessourceResponse> service() {
        return service;
    }
}
