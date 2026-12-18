package com.airport.operations.service;

import com.airport.common.crud.CrudService;
import com.airport.common.util.Textes;
import com.airport.operations.dto.InfrastructureDto.HangarRequest;
import com.airport.operations.dto.InfrastructureDto.HangarResponse;
import com.airport.operations.entity.Hangar;
import com.airport.operations.repository.HangarRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

@Service
public class HangarService extends CrudService<Hangar, HangarRequest, HangarResponse> {

    private final HangarRepository repository;

    public HangarService(HangarRepository repository) {
        this.repository = repository;
    }

    @Override protected JpaRepository<Hangar, Long> repository() { return repository; }
    @Override protected String resourceName() { return "Hangar"; }
    @Override protected Hangar newEntity() { return new Hangar(); }
    @Override protected Sort sort() { return Sort.by("code"); }

    @Override
    protected void apply(HangarRequest request, Hangar entity) {
        entity.setCode(Textes.majuscules(request.code()));
        entity.setNom(request.nom().trim());
        entity.setCapaciteAvions(request.capaciteAvions());
        entity.setStatut(Ressources.statut(request.statut()));
    }

    @Override
    protected HangarResponse toResponse(Hangar entity) {
        return HangarResponse.from(entity);
    }
}
