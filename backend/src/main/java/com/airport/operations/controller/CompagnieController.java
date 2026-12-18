package com.airport.operations.controller;

import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.operations.dto.FlotteDto.CompagnieRequest;
import com.airport.operations.dto.FlotteDto.CompagnieResponse;
import com.airport.operations.service.CompagnieService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Compagnies aériennes : GET/POST /api/operations/compagnies, GET/PUT/DELETE /api/operations/compagnies/{id} (see CrudController). */
@RestController
@RequestMapping("/api/operations/compagnies")
public class CompagnieController extends CrudController<CompagnieRequest, CompagnieResponse> {

    private final CompagnieService service;

    public CompagnieController(CompagnieService service) {
        this.service = service;
    }

    @Override
    protected CrudService<?, CompagnieRequest, CompagnieResponse> service() {
        return service;
    }
}
