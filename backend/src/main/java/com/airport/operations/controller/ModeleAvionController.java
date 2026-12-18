package com.airport.operations.controller;

import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.operations.dto.FlotteDto.ModeleRequest;
import com.airport.operations.dto.FlotteDto.ModeleResponse;
import com.airport.operations.service.ModeleAvionService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Modèles d'avion : GET/POST /api/operations/modeles, GET/PUT/DELETE /api/operations/modeles/{id} (see CrudController). */
@RestController
@RequestMapping("/api/operations/modeles")
public class ModeleAvionController extends CrudController<ModeleRequest, ModeleResponse> {

    private final ModeleAvionService service;

    public ModeleAvionController(ModeleAvionService service) {
        this.service = service;
    }

    @Override
    protected CrudService<?, ModeleRequest, ModeleResponse> service() {
        return service;
    }
}
