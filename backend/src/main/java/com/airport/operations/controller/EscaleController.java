package com.airport.operations.controller;

import com.airport.common.crud.ChangementStatutRequest;
import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.operations.dto.SolDto.EscaleRequest;
import com.airport.operations.dto.SolDto.EscaleResponse;
import com.airport.operations.service.EscaleService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Turnarounds: CRUD + POST /api/operations/escales/{id}/statut. */
@RestController
@RequestMapping("/api/operations/escales")
public class EscaleController extends CrudController<EscaleRequest, EscaleResponse> {

    private final EscaleService service;

    public EscaleController(EscaleService service) {
        this.service = service;
    }

    @Override
    protected CrudService<?, EscaleRequest, EscaleResponse> service() {
        return service;
    }

    @PostMapping("/{id}/statut")
    public EscaleResponse changerStatut(@PathVariable Long id, @Valid @RequestBody ChangementStatutRequest request) {
        return service.changerStatut(id, request);
    }
}
