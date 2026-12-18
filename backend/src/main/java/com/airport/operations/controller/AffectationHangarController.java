package com.airport.operations.controller;

import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.operations.dto.AffectationDto.HangarRequest;
import com.airport.operations.dto.AffectationDto.HangarResponse;
import com.airport.operations.service.AffectationHangarService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Avions en hangar : GET/POST /api/operations/affectations-hangars, GET/PUT/DELETE /api/operations/affectations-hangars/{id} (see CrudController). */
@RestController
@RequestMapping("/api/operations/affectations-hangars")
public class AffectationHangarController extends CrudController<HangarRequest, HangarResponse> {

    private final AffectationHangarService service;

    public AffectationHangarController(AffectationHangarService service) {
        this.service = service;
    }

    @Override
    protected CrudService<?, HangarRequest, HangarResponse> service() {
        return service;
    }
}
