package com.airport.operations.service;

import com.airport.common.crud.CrudService;
import com.airport.common.util.Enums;
import com.airport.common.util.Textes;
import com.airport.operations.dto.SolDto.EnginRequest;
import com.airport.operations.dto.SolDto.EnginResponse;
import com.airport.operations.entity.EnginPiste;
import com.airport.operations.repository.EnginPisteRepository;
import com.airport.operations.repository.SocieteHandlingRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

/** Apron vehicles. */
@Service
public class EnginService extends CrudService<EnginPiste, EnginRequest, EnginResponse> {

    private final EnginPisteRepository repository;
    private final SocieteHandlingRepository societeRepository;

    public EnginService(EnginPisteRepository repository, SocieteHandlingRepository societeRepository) {
        this.repository = repository;
        this.societeRepository = societeRepository;
    }

    @Override protected JpaRepository<EnginPiste, Long> repository() { return repository; }
    @Override protected String resourceName() { return "Engin de piste"; }
    @Override protected EnginPiste newEntity() { return new EnginPiste(); }
    @Override protected Sort sort() { return Sort.by("code"); }

    @Override
    protected void apply(EnginRequest request, EnginPiste entity) {
        entity.setCode(Textes.majuscules(request.code()));
        entity.setTypeEngin(Enums.required(EnginPiste.Type.class, request.typeEngin(), "Type d'engin"));
        entity.setSociete(trouver(societeRepository, request.societeId(), "Société de handling"));
        entity.setStatut(Ressources.statut(request.statut()));
    }

    @Override
    protected EnginResponse toResponse(EnginPiste entity) {
        return EnginResponse.from(entity);
    }
}
