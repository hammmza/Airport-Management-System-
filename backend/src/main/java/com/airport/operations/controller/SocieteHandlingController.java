package com.airport.operations.controller;

import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.operations.dto.SolDto.SocieteRequest;
import com.airport.operations.dto.SolDto.SocieteResponse;
import com.airport.operations.service.SocieteHandlingService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Sociétés d'assistance au sol : GET/POST /api/operations/societes-handling, GET/PUT/DELETE /api/operations/societes-handling/{id} (see CrudController). */
@RestController
@RequestMapping("/api/operations/societes-handling")
public class SocieteHandlingController extends CrudController<SocieteRequest, SocieteResponse> {

    private final SocieteHandlingService service;

    public SocieteHandlingController(SocieteHandlingService service) {
        this.service = service;
    }

    @Override
    protected CrudService<?, SocieteRequest, SocieteResponse> service() {
        return service;
    }
}
