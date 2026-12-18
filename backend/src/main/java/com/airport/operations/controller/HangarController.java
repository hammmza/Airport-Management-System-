package com.airport.operations.controller;

import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.operations.dto.InfrastructureDto.HangarRequest;
import com.airport.operations.dto.InfrastructureDto.HangarResponse;
import com.airport.operations.service.HangarService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Hangars : GET/POST /api/operations/hangars, GET/PUT/DELETE /api/operations/hangars/{id} (see CrudController). */
@RestController
@RequestMapping("/api/operations/hangars")
public class HangarController extends CrudController<HangarRequest, HangarResponse> {

    private final HangarService service;

    public HangarController(HangarService service) {
        this.service = service;
    }

    @Override
    protected CrudService<?, HangarRequest, HangarResponse> service() {
        return service;
    }
}
