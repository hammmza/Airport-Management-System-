package com.airport.operations.controller;

import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.operations.dto.InfrastructureDto.PisteRequest;
import com.airport.operations.dto.InfrastructureDto.PisteResponse;
import com.airport.operations.service.PisteService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Pistes : GET/POST /api/operations/pistes, GET/PUT/DELETE /api/operations/pistes/{id} (see CrudController). */
@RestController
@RequestMapping("/api/operations/pistes")
public class PisteController extends CrudController<PisteRequest, PisteResponse> {

    private final PisteService service;

    public PisteController(PisteService service) {
        this.service = service;
    }

    @Override
    protected CrudService<?, PisteRequest, PisteResponse> service() {
        return service;
    }
}
