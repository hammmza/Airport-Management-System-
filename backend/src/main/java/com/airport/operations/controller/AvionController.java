package com.airport.operations.controller;

import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.operations.dto.FlotteDto.AvionRequest;
import com.airport.operations.dto.FlotteDto.AvionResponse;
import com.airport.operations.service.AvionService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Avions : GET/POST /api/operations/avions, GET/PUT/DELETE /api/operations/avions/{id} (see CrudController). */
@RestController
@RequestMapping("/api/operations/avions")
public class AvionController extends CrudController<AvionRequest, AvionResponse> {

    private final AvionService service;

    public AvionController(AvionService service) {
        this.service = service;
    }

    @Override
    protected CrudService<?, AvionRequest, AvionResponse> service() {
        return service;
    }
}
