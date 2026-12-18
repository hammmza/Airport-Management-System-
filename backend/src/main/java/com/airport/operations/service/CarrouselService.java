package com.airport.operations.service;

import com.airport.common.crud.CrudService;
import com.airport.common.util.Textes;
import com.airport.operations.dto.InfrastructureDto.EquipementTerminalRequest;
import com.airport.operations.dto.InfrastructureDto.EquipementTerminalResponse;
import com.airport.operations.entity.CarrouselBagage;
import com.airport.operations.repository.CarrouselBagageRepository;
import com.airport.operations.repository.TerminalRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

/** Baggage-claim carousels. */
@Service
public class CarrouselService
        extends CrudService<CarrouselBagage, EquipementTerminalRequest, EquipementTerminalResponse> {

    private final CarrouselBagageRepository repository;
    private final TerminalRepository terminalRepository;

    public CarrouselService(CarrouselBagageRepository repository, TerminalRepository terminalRepository) {
        this.repository = repository;
        this.terminalRepository = terminalRepository;
    }

    @Override protected JpaRepository<CarrouselBagage, Long> repository() { return repository; }
    @Override protected String resourceName() { return "Carrousel"; }
    @Override protected CarrouselBagage newEntity() { return new CarrouselBagage(); }
    @Override protected Sort sort() { return Sort.by("code"); }

    @Override
    protected void apply(EquipementTerminalRequest request, CarrouselBagage entity) {
        entity.setCode(Textes.majuscules(request.code()));
        entity.setTerminal(trouver(terminalRepository, request.terminalId(), "Terminal"));
        entity.setStatut(Ressources.statut(request.statut()));
    }

    @Override
    protected EquipementTerminalResponse toResponse(CarrouselBagage entity) {
        return EquipementTerminalResponse.from(entity);
    }
}
