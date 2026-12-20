package com.airport.operations.controller;

import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.operations.dto.SolDto.ControleRequest;
import com.airport.operations.dto.SolDto.ControleResponse;
import com.airport.operations.service.ControleEscaleService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Contrôles d'escale : GET/POST /api/operations/controles-escale, GET/PUT/DELETE /api/operations/controles-escale/{id} (see CrudController). */
@RestController
@RequestMapping("/api/operations/controles-escale")
public class ControleEscaleController extends CrudController<ControleRequest, ControleResponse> {

    private final ControleEscaleService service;

    public ControleEscaleController(ControleEscaleService service) {
        this.service = service;
    }

    @Override
    protected CrudService<?, ControleRequest, ControleResponse> service() {
        return service;
    }
}
