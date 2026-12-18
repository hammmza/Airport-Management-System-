package com.airport.operations.controller;

import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.operations.dto.AffectationDto.EquipageRequest;
import com.airport.operations.dto.AffectationDto.EquipageResponse;
import com.airport.operations.service.EquipageVolService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Équipages des vols : GET/POST /api/operations/equipages, GET/PUT/DELETE /api/operations/equipages/{id} (see CrudController). */
@RestController
@RequestMapping("/api/operations/equipages")
public class EquipageVolController extends CrudController<EquipageRequest, EquipageResponse> {

    private final EquipageVolService service;

    public EquipageVolController(EquipageVolService service) {
        this.service = service;
    }

    @Override
    protected CrudService<?, EquipageRequest, EquipageResponse> service() {
        return service;
    }
}
