package com.airport.operations.controller;

import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.operations.dto.SolDto.MembreRequest;
import com.airport.operations.dto.SolDto.MembreResponse;
import com.airport.operations.service.MembreEquipageService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Membres d'équipage : GET/POST /api/operations/membres-equipage, GET/PUT/DELETE /api/operations/membres-equipage/{id} (see CrudController). */
@RestController
@RequestMapping("/api/operations/membres-equipage")
public class MembreEquipageController extends CrudController<MembreRequest, MembreResponse> {

    private final MembreEquipageService service;

    public MembreEquipageController(MembreEquipageService service) {
        this.service = service;
    }

    @Override
    protected CrudService<?, MembreRequest, MembreResponse> service() {
        return service;
    }
}
