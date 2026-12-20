package com.airport.operations.service;

import com.airport.common.crud.CrudService;
import com.airport.common.util.Textes;
import com.airport.operations.dto.InfrastructureDto.PisteRequest;
import com.airport.operations.dto.InfrastructureDto.PisteResponse;
import com.airport.operations.entity.Piste;
import com.airport.operations.repository.PisteRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

@Service
public class PisteService extends CrudService<Piste, PisteRequest, PisteResponse> {

    private final PisteRepository repository;

    public PisteService(PisteRepository repository) {
        this.repository = repository;
    }

    @Override protected JpaRepository<Piste, Long> repository() { return repository; }
    @Override protected String resourceName() { return "Piste"; }
    @Override protected Piste newEntity() { return new Piste(); }
    @Override protected Sort sort() { return Sort.by("code"); }

    @Override
    protected void apply(PisteRequest request, Piste entity) {
        entity.setCode(Textes.majuscules(request.code()));
        entity.setLongueurM(request.longueurM());
        entity.setLargeurM(request.largeurM());
        entity.setRevetement(Textes.nettoyer(request.revetement()));
        entity.setStatut(Ressources.statut(request.statut()));
    }

    @Override
    protected PisteResponse toResponse(Piste entity) {
        return PisteResponse.from(entity);
    }
}
