package com.airport.operations.service;

import com.airport.common.crud.CrudService;
import com.airport.common.util.Textes;
import com.airport.operations.dto.InfrastructureDto.PosteRequest;
import com.airport.operations.dto.InfrastructureDto.PosteResponse;
import com.airport.operations.entity.PosteStationnement;
import com.airport.operations.repository.PosteStationnementRepository;
import com.airport.operations.repository.TerminalRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

/** Aircraft parking stands. */
@Service
public class PosteService extends CrudService<PosteStationnement, PosteRequest, PosteResponse> {

    private final PosteStationnementRepository repository;
    private final TerminalRepository terminalRepository;

    public PosteService(PosteStationnementRepository repository, TerminalRepository terminalRepository) {
        this.repository = repository;
        this.terminalRepository = terminalRepository;
    }

    @Override protected JpaRepository<PosteStationnement, Long> repository() { return repository; }
    @Override protected String resourceName() { return "Poste de stationnement"; }
    @Override protected PosteStationnement newEntity() { return new PosteStationnement(); }
    @Override protected Sort sort() { return Sort.by("code"); }

    @Override
    protected void apply(PosteRequest request, PosteStationnement entity) {
        entity.setCode(Textes.majuscules(request.code()));
        entity.setTerminal(trouver(terminalRepository, request.terminalId(), "Terminal"));
        entity.setTypePoste(Ressources.typeAcces(request.typePoste()));
        entity.setStatut(Ressources.statut(request.statut()));
    }

    @Override
    protected PosteResponse toResponse(PosteStationnement entity) {
        return PosteResponse.from(entity);
    }
}
