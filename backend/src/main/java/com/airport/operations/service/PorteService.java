package com.airport.operations.service;

import com.airport.common.crud.CrudService;
import com.airport.common.util.Textes;
import com.airport.operations.dto.InfrastructureDto.PorteRequest;
import com.airport.operations.dto.InfrastructureDto.PorteResponse;
import com.airport.operations.entity.PorteEmbarquement;
import com.airport.operations.repository.PorteEmbarquementRepository;
import com.airport.operations.repository.TerminalRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Boarding gates. Filter: ?terminalId=1. */
@Service
public class PorteService extends CrudService<PorteEmbarquement, PorteRequest, PorteResponse> {

    private final PorteEmbarquementRepository repository;
    private final TerminalRepository terminalRepository;

    public PorteService(PorteEmbarquementRepository repository, TerminalRepository terminalRepository) {
        this.repository = repository;
        this.terminalRepository = terminalRepository;
    }

    @Override protected JpaRepository<PorteEmbarquement, Long> repository() { return repository; }
    @Override protected String resourceName() { return "Porte"; }
    @Override protected PorteEmbarquement newEntity() { return new PorteEmbarquement(); }
    @Override protected Sort sort() { return Sort.by("code"); }

    @Override
    protected List<PorteEmbarquement> search(Map<String, String> filters) {
        Long terminalId = filterLong(filters, "terminalId");
        return repository.findAll(sort()).stream()
                .filter(p -> terminalId == null || Objects.equals(p.getTerminal().getId(), terminalId))
                .toList();
    }

    @Override
    protected void apply(PorteRequest request, PorteEmbarquement entity) {
        entity.setCode(Textes.majuscules(request.code()));
        entity.setTerminal(trouver(terminalRepository, request.terminalId(), "Terminal"));
        entity.setTypePorte(Ressources.typeAcces(request.typePorte()));
        entity.setStatut(Ressources.statut(request.statut()));
    }

    @Override
    protected PorteResponse toResponse(PorteEmbarquement entity) {
        return PorteResponse.from(entity);
    }
}
