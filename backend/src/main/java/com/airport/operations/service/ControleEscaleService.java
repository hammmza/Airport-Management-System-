package com.airport.operations.service;

import com.airport.common.crud.CrudService;
import com.airport.common.exception.BusinessRuleException;
import com.airport.common.util.Enums;
import com.airport.common.util.Textes;
import com.airport.operations.dto.SolDto.ControleRequest;
import com.airport.operations.dto.SolDto.ControleResponse;
import com.airport.operations.entity.ControleEscale;
import com.airport.operations.repository.ControleEscaleRepository;
import com.airport.operations.repository.EscaleAvionRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Checks of a turnaround. A NON_CONFORME result must explain the problem (commentaire). */
@Service
public class ControleEscaleService extends CrudService<ControleEscale, ControleRequest, ControleResponse> {

    private final ControleEscaleRepository repository;
    private final EscaleAvionRepository escaleRepository;

    public ControleEscaleService(ControleEscaleRepository repository, EscaleAvionRepository escaleRepository) {
        this.repository = repository;
        this.escaleRepository = escaleRepository;
    }

    @Override protected JpaRepository<ControleEscale, Long> repository() { return repository; }
    @Override protected String resourceName() { return "Contrôle d'escale"; }
    @Override protected ControleEscale newEntity() { return new ControleEscale(); }
    @Override protected Sort sort() { return Sort.by(Sort.Direction.DESC, "dateControle"); }

    @Override
    protected List<ControleEscale> search(Map<String, String> filters) {
        Long escaleId = filterLong(filters, "escaleId");
        return repository.findAll(sort()).stream()
                .filter(c -> escaleId == null || Objects.equals(c.getEscale().getId(), escaleId))
                .toList();
    }

    @Override
    protected void apply(ControleRequest request, ControleEscale controle) {
        ControleEscale.Resultat resultat =
                Enums.required(ControleEscale.Resultat.class, request.resultat(), "Résultat");
        String commentaire = Textes.nettoyer(request.commentaire());
        if (resultat == ControleEscale.Resultat.NON_CONFORME && commentaire == null) {
            throw new BusinessRuleException("Un contrôle non conforme doit décrire le problème (commentaire).");
        }
        controle.setEscale(trouver(escaleRepository, request.escaleId(), "Escale"));
        controle.setTypeControle(Enums.required(ControleEscale.Type.class, request.typeControle(), "Type"));
        controle.setResultat(resultat);
        controle.setCommentaire(commentaire);
        controle.setDateControle(request.dateControle());
        controle.setControleur(request.controleur().trim());
    }

    @Override
    protected ControleResponse toResponse(ControleEscale entity) {
        return ControleResponse.from(entity);
    }
}
