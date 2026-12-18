package com.airport.operations.service;

import com.airport.common.crud.CrudService;
import com.airport.common.util.Textes;
import com.airport.common.exception.BusinessRuleException;
import com.airport.operations.dto.FlotteDto.ModeleRequest;
import com.airport.operations.dto.FlotteDto.ModeleResponse;
import com.airport.operations.entity.ModeleAvion;
import com.airport.operations.repository.ModeleAvionRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

/** Aircraft types. The total seat count must be positive. */
@Service
public class ModeleAvionService extends CrudService<ModeleAvion, ModeleRequest, ModeleResponse> {

    private final ModeleAvionRepository repository;

    public ModeleAvionService(ModeleAvionRepository repository) {
        this.repository = repository;
    }

    @Override protected JpaRepository<ModeleAvion, Long> repository() { return repository; }
    @Override protected String resourceName() { return "Modèle d'avion"; }
    @Override protected ModeleAvion newEntity() { return new ModeleAvion(); }
    @Override protected Sort sort() { return Sort.by("code"); }

    @Override
    protected void apply(ModeleRequest request, ModeleAvion entity) {
        if (request.capaciteEconomique() + request.capaciteAffaires() <= 0) {
            throw new BusinessRuleException("Un modèle doit avoir au moins un siège.");
        }
        entity.setCode(Textes.majuscules(request.code()));
        entity.setConstructeur(request.constructeur().trim());
        entity.setDesignation(request.designation().trim());
        entity.setCapaciteEconomique(request.capaciteEconomique());
        entity.setCapaciteAffaires(request.capaciteAffaires());
        entity.setAutonomieKm(request.autonomieKm());
    }

    @Override
    protected ModeleResponse toResponse(ModeleAvion entity) {
        return ModeleResponse.from(entity);
    }
}
