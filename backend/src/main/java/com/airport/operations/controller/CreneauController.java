package com.airport.operations.controller;

import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.operations.dto.AffectationDto.CreneauRequest;
import com.airport.operations.dto.AffectationDto.CreneauResponse;
import com.airport.operations.service.CreneauService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Créneaux de piste : GET/POST /api/operations/creneaux, GET/PUT/DELETE /api/operations/creneaux/{id} (see CrudController). */
@RestController
@RequestMapping("/api/operations/creneaux")
public class CreneauController extends CrudController<CreneauRequest, CreneauResponse> {

    private final CreneauService service;

    public CreneauController(CreneauService service) {
        this.service = service;
    }

    @Override
    protected CrudService<?, CreneauRequest, CreneauResponse> service() {
        return service;
    }
}
