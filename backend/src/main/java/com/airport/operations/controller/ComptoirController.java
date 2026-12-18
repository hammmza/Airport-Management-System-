package com.airport.operations.controller;

import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.operations.dto.InfrastructureDto.EquipementTerminalRequest;
import com.airport.operations.dto.InfrastructureDto.EquipementTerminalResponse;
import com.airport.operations.service.ComptoirService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Comptoirs d'enregistrement : GET/POST /api/operations/comptoirs, GET/PUT/DELETE /api/operations/comptoirs/{id} (see CrudController). */
@RestController
@RequestMapping("/api/operations/comptoirs")
public class ComptoirController extends CrudController<EquipementTerminalRequest, EquipementTerminalResponse> {

    private final ComptoirService service;

    public ComptoirController(ComptoirService service) {
        this.service = service;
    }

    @Override
    protected CrudService<?, EquipementTerminalRequest, EquipementTerminalResponse> service() {
        return service;
    }
}
