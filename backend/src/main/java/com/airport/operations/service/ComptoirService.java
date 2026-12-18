package com.airport.operations.service;

import com.airport.common.crud.CrudService;
import com.airport.common.util.Textes;
import com.airport.operations.dto.InfrastructureDto.EquipementTerminalRequest;
import com.airport.operations.dto.InfrastructureDto.EquipementTerminalResponse;
import com.airport.operations.entity.ComptoirEnregistrement;
import com.airport.operations.repository.ComptoirEnregistrementRepository;
import com.airport.operations.repository.TerminalRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

/** Check-in counters. */
@Service
public class ComptoirService
        extends CrudService<ComptoirEnregistrement, EquipementTerminalRequest, EquipementTerminalResponse> {

    private final ComptoirEnregistrementRepository repository;
    private final TerminalRepository terminalRepository;

    public ComptoirService(ComptoirEnregistrementRepository repository, TerminalRepository terminalRepository) {
        this.repository = repository;
        this.terminalRepository = terminalRepository;
    }

    @Override protected JpaRepository<ComptoirEnregistrement, Long> repository() { return repository; }
    @Override protected String resourceName() { return "Comptoir"; }
    @Override protected ComptoirEnregistrement newEntity() { return new ComptoirEnregistrement(); }
    @Override protected Sort sort() { return Sort.by("code"); }

    @Override
    protected void apply(EquipementTerminalRequest request, ComptoirEnregistrement entity) {
        entity.setCode(Textes.majuscules(request.code()));
        entity.setTerminal(trouver(terminalRepository, request.terminalId(), "Terminal"));
        entity.setStatut(Ressources.statut(request.statut()));
    }

    @Override
    protected EquipementTerminalResponse toResponse(ComptoirEnregistrement entity) {
        return EquipementTerminalResponse.from(entity);
    }
}
