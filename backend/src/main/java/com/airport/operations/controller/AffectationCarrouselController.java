package com.airport.operations.controller;

import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.operations.dto.AffectationDto.VolRessourceRequest;
import com.airport.operations.dto.AffectationDto.VolRessourceResponse;
import com.airport.operations.service.AffectationCarrouselService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Affectations des carrousels : GET/POST /api/operations/affectations-carrousels, GET/PUT/DELETE /api/operations/affectations-carrousels/{id} (see CrudController). */
@RestController
@RequestMapping("/api/operations/affectations-carrousels")
public class AffectationCarrouselController extends CrudController<VolRessourceRequest, VolRessourceResponse> {

    private final AffectationCarrouselService service;

    public AffectationCarrouselController(AffectationCarrouselService service) {
        this.service = service;
    }

    @Override
    protected CrudService<?, VolRessourceRequest, VolRessourceResponse> service() {
        return service;
    }
}
