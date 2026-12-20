package com.airport.operations.service;

import com.airport.common.crud.CrudService;
import com.airport.common.util.Textes;
import com.airport.operations.dto.SolDto.SocieteRequest;
import com.airport.operations.dto.SolDto.SocieteResponse;
import com.airport.operations.entity.SocieteHandling;
import com.airport.operations.repository.SocieteHandlingRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

@Service
public class SocieteHandlingService extends CrudService<SocieteHandling, SocieteRequest, SocieteResponse> {

    private final SocieteHandlingRepository repository;

    public SocieteHandlingService(SocieteHandlingRepository repository) {
        this.repository = repository;
    }

    @Override protected JpaRepository<SocieteHandling, Long> repository() { return repository; }
    @Override protected String resourceName() { return "Société de handling"; }
    @Override protected SocieteHandling newEntity() { return new SocieteHandling(); }
    @Override protected Sort sort() { return Sort.by("nom"); }

    @Override
    protected void apply(SocieteRequest request, SocieteHandling entity) {
        entity.setCode(Textes.majuscules(request.code()));
        entity.setNom(request.nom().trim());
        entity.setTelephone(Textes.nettoyer(request.telephone()));
        entity.setEmail(Textes.nettoyer(request.email()));
        entity.setActif(request.actif() == null || request.actif());
    }

    @Override
    protected SocieteResponse toResponse(SocieteHandling entity) {
        return SocieteResponse.from(entity);
    }
}
