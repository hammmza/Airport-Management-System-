package com.airport.operations.controller;

import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.operations.dto.SolDto.EnginRequest;
import com.airport.operations.dto.SolDto.EnginResponse;
import com.airport.operations.service.EnginService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Engins de piste : GET/POST /api/operations/engins, GET/PUT/DELETE /api/operations/engins/{id} (see CrudController). */
@RestController
@RequestMapping("/api/operations/engins")
public class EnginController extends CrudController<EnginRequest, EnginResponse> {

    private final EnginService service;

    public EnginController(EnginService service) {
        this.service = service;
    }

    @Override
    protected CrudService<?, EnginRequest, EnginResponse> service() {
        return service;
    }
}
