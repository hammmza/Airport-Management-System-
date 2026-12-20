package com.airport.operations.controller;

import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.operations.dto.AffectationDto.StationnementRequest;
import com.airport.operations.dto.AffectationDto.StationnementResponse;
import com.airport.operations.service.AffectationStationnementService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Stationnement des avions : GET/POST /api/operations/affectations-stationnement, GET/PUT/DELETE /api/operations/affectations-stationnement/{id} (see CrudController). */
@RestController
@RequestMapping("/api/operations/affectations-stationnement")
public class AffectationStationnementController extends CrudController<StationnementRequest, StationnementResponse> {

    private final AffectationStationnementService service;

    public AffectationStationnementController(AffectationStationnementService service) {
        this.service = service;
    }

    @Override
    protected CrudService<?, StationnementRequest, StationnementResponse> service() {
        return service;
    }
}
