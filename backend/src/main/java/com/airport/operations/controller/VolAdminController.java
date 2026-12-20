package com.airport.operations.controller;

import com.airport.common.crud.ChangementStatutRequest;
import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.operations.dto.VolAdminDto.Request;
import com.airport.operations.dto.VolAdminDto.Response;
import com.airport.operations.service.VolAdminService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Flights for operations (permission VOLS_GERER to write):
 *   GET/POST /api/operations/vols, GET/PUT/DELETE /api/operations/vols/{id}
 *   POST /api/operations/vols/{id}/statut   { "statut": "RETARDE", "commentaire": "..." }
 * The public read-only list used by the passenger module stays GET /api/vols.
 */
@RestController
@RequestMapping("/api/operations/vols")
public class VolAdminController extends CrudController<Request, Response> {

    private final VolAdminService service;

    public VolAdminController(VolAdminService service) {
        this.service = service;
    }

    @Override
    protected CrudService<?, Request, Response> service() {
        return service;
    }

    @PostMapping("/{id}/statut")
    public Response changerStatut(@PathVariable Long id, @Valid @RequestBody ChangementStatutRequest request) {
        return service.changerStatut(id, request);
    }
}
