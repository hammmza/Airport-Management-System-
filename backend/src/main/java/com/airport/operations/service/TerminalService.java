package com.airport.operations.service;

import com.airport.common.crud.CrudService;
import com.airport.common.util.Textes;
import com.airport.operations.dto.InfrastructureDto.TerminalRequest;
import com.airport.operations.dto.InfrastructureDto.TerminalResponse;
import com.airport.operations.entity.Terminal;
import com.airport.operations.repository.TerminalRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

@Service
public class TerminalService extends CrudService<Terminal, TerminalRequest, TerminalResponse> {

    private final TerminalRepository repository;

    public TerminalService(TerminalRepository repository) {
        this.repository = repository;
    }

    @Override protected JpaRepository<Terminal, Long> repository() { return repository; }
    @Override protected String resourceName() { return "Terminal"; }
    @Override protected Terminal newEntity() { return new Terminal(); }
    @Override protected Sort sort() { return Sort.by("code"); }

    @Override
    protected void apply(TerminalRequest request, Terminal entity) {
        entity.setCode(Textes.majuscules(request.code()));
        entity.setNom(request.nom().trim());
        entity.setCapacitePassagersHeure(request.capacitePassagersHeure());
        entity.setActif(request.actif() == null || request.actif());
    }

    @Override
    protected TerminalResponse toResponse(Terminal entity) {
        return TerminalResponse.from(entity);
    }
}
