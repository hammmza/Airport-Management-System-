package com.airport.operations.controller;

import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.operations.dto.InfrastructureDto.PorteRequest;
import com.airport.operations.dto.InfrastructureDto.PorteResponse;
import com.airport.operations.service.PorteService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Portes d'embarquement : GET/POST /api/operations/portes, GET/PUT/DELETE /api/operations/portes/{id} (see CrudController). */
@RestController
@RequestMapping("/api/operations/portes")
public class PorteController extends CrudController<PorteRequest, PorteResponse> {

    private final PorteService service;

    public PorteController(PorteService service) {
        this.service = service;
    }

    @Override
    protected CrudService<?, PorteRequest, PorteResponse> service() {
        return service;
    }
}
