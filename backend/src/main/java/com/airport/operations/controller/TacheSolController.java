package com.airport.operations.controller;

import com.airport.common.crud.ChangementStatutRequest;
import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.operations.dto.SolDto.TacheRequest;
import com.airport.operations.dto.SolDto.TacheResponse;
import com.airport.operations.service.TacheSolService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Ground-handling tasks: CRUD + POST /api/operations/taches-sol/{id}/statut. */
@RestController
@RequestMapping("/api/operations/taches-sol")
public class TacheSolController extends CrudController<TacheRequest, TacheResponse> {

    private final TacheSolService service;

    public TacheSolController(TacheSolService service) {
        this.service = service;
    }

    @Override
    protected CrudService<?, TacheRequest, TacheResponse> service() {
        return service;
    }

    @PostMapping("/{id}/statut")
    public TacheResponse changerStatut(@PathVariable Long id, @Valid @RequestBody ChangementStatutRequest request) {
        return service.changerStatut(id, request);
    }
}
