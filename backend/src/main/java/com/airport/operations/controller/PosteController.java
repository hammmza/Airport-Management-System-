package com.airport.operations.controller;

import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.operations.dto.InfrastructureDto.PosteRequest;
import com.airport.operations.dto.InfrastructureDto.PosteResponse;
import com.airport.operations.service.PosteService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Postes de stationnement : GET/POST /api/operations/postes, GET/PUT/DELETE /api/operations/postes/{id} (see CrudController). */
@RestController
@RequestMapping("/api/operations/postes")
public class PosteController extends CrudController<PosteRequest, PosteResponse> {

    private final PosteService service;

    public PosteController(PosteService service) {
        this.service = service;
    }

    @Override
    protected CrudService<?, PosteRequest, PosteResponse> service() {
        return service;
    }
}
