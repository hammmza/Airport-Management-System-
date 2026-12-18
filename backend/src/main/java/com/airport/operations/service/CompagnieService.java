package com.airport.operations.service;

import com.airport.common.crud.CrudService;
import com.airport.common.util.Textes;
import com.airport.operations.dto.FlotteDto.CompagnieRequest;
import com.airport.operations.dto.FlotteDto.CompagnieResponse;
import com.airport.operations.entity.CompagnieAerienne;
import com.airport.operations.repository.CompagnieAerienneRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

/** Airlines. An airline that has flights cannot be deleted (409): set it inactive instead. */
@Service
public class CompagnieService extends CrudService<CompagnieAerienne, CompagnieRequest, CompagnieResponse> {

    private final CompagnieAerienneRepository repository;

    public CompagnieService(CompagnieAerienneRepository repository) {
        this.repository = repository;
    }

    @Override protected JpaRepository<CompagnieAerienne, Long> repository() { return repository; }
    @Override protected String resourceName() { return "Compagnie"; }
    @Override protected CompagnieAerienne newEntity() { return new CompagnieAerienne(); }
    @Override protected Sort sort() { return Sort.by("nom"); }

    @Override
    protected void apply(CompagnieRequest request, CompagnieAerienne entity) {
        entity.setCodeIata(Textes.majuscules(request.codeIata()));
        entity.setCodeOaci(Textes.majuscules(request.codeOaci()));
        entity.setNom(request.nom().trim());
        entity.setPays(request.pays());
        entity.setActif(request.actif() == null || request.actif());
    }

    @Override
    protected CompagnieResponse toResponse(CompagnieAerienne entity) {
        return CompagnieResponse.from(entity);
    }
}
