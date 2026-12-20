package com.airport.operations.controller;

import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.operations.dto.InfrastructureDto.TerminalRequest;
import com.airport.operations.dto.InfrastructureDto.TerminalResponse;
import com.airport.operations.service.TerminalService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Terminaux : GET/POST /api/operations/terminaux, GET/PUT/DELETE /api/operations/terminaux/{id} (see CrudController). */
@RestController
@RequestMapping("/api/operations/terminaux")
public class TerminalController extends CrudController<TerminalRequest, TerminalResponse> {

    private final TerminalService service;

    public TerminalController(TerminalService service) {
        this.service = service;
    }

    @Override
    protected CrudService<?, TerminalRequest, TerminalResponse> service() {
        return service;
    }
}
