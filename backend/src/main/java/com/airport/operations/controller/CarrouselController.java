package com.airport.operations.controller;

import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.operations.dto.InfrastructureDto.EquipementTerminalRequest;
import com.airport.operations.dto.InfrastructureDto.EquipementTerminalResponse;
import com.airport.operations.service.CarrouselService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Carrousels à bagages : GET/POST /api/operations/carrousels, GET/PUT/DELETE /api/operations/carrousels/{id} (see CrudController). */
@RestController
@RequestMapping("/api/operations/carrousels")
public class CarrouselController extends CrudController<EquipementTerminalRequest, EquipementTerminalResponse> {

    private final CarrouselService service;

    public CarrouselController(CarrouselService service) {
        this.service = service;
    }

    @Override
    protected CrudService<?, EquipementTerminalRequest, EquipementTerminalResponse> service() {
        return service;
    }
}
