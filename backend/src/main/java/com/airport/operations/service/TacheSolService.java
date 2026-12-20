package com.airport.operations.service;

import com.airport.common.crud.ChangementStatutRequest;
import com.airport.common.crud.CrudService;
import com.airport.common.exception.BusinessRuleException;
import com.airport.common.util.Enums;
import com.airport.common.util.Periodes;
import com.airport.operations.dto.SolDto.TacheRequest;
import com.airport.operations.dto.SolDto.TacheResponse;
import com.airport.operations.entity.EnginPiste;
import com.airport.operations.entity.EscaleAvion;
import com.airport.operations.entity.SocieteHandling;
import com.airport.operations.entity.TacheSol;
import com.airport.operations.repository.EnginPisteRepository;
import com.airport.operations.repository.EscaleAvionRepository;
import com.airport.operations.repository.SocieteHandlingRepository;
import com.airport.operations.repository.TacheSolRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Ground-handling tasks. Rules: the task fits in its turnaround; the company is active;
 * the vehicle is available and not used by another task at the same time.
 * Status: PLANIFIEE -> EN_COURS -> TERMINEE, or ANNULEE (before TERMINEE).
 */
@Service
public class TacheSolService extends CrudService<TacheSol, TacheRequest, TacheResponse> {

    private final TacheSolRepository repository;
    private final EscaleAvionRepository escaleRepository;
    private final SocieteHandlingRepository societeRepository;
    private final EnginPisteRepository enginRepository;

    public TacheSolService(TacheSolRepository repository, EscaleAvionRepository escaleRepository,
                           SocieteHandlingRepository societeRepository, EnginPisteRepository enginRepository) {
        this.repository = repository;
        this.escaleRepository = escaleRepository;
        this.societeRepository = societeRepository;
        this.enginRepository = enginRepository;
    }

    @Override protected JpaRepository<TacheSol, Long> repository() { return repository; }
    @Override protected String resourceName() { return "Tâche au sol"; }
    @Override protected TacheSol newEntity() { return new TacheSol(); }
    @Override protected Sort sort() { return Sort.by("debutPrevu"); }

    @Override
    protected List<TacheSol> search(Map<String, String> filters) {
        Long escaleId = filterLong(filters, "escaleId");
        String statut = filter(filters, "statut");
        return repository.findAll(sort()).stream()
                .filter(t -> escaleId == null || Objects.equals(t.getEscale().getId(), escaleId))
                .filter(t -> statut == null || t.getStatut().name().equals(statut))
                .toList();
    }

    @Override
    protected void apply(TacheRequest request, TacheSol tache) {
        Periodes.verifierOrdre(request.debutPrevu(), request.finPrevue(), "Tâche");
        EscaleAvion escale = trouver(escaleRepository, request.escaleId(), "Escale");
        if (request.debutPrevu().isBefore(escale.getArriveePrevue())
                || request.finPrevue().isAfter(escale.getDepartPrevu())) {
            throw new BusinessRuleException("La tâche doit se dérouler pendant l'escale ("
                    + escale.getArriveePrevue() + " → " + escale.getDepartPrevu() + ").");
        }
        SocieteHandling societe = trouver(societeRepository, request.societeId(), "Société de handling");
        if (!Boolean.TRUE.equals(societe.getActif())) {
            throw new BusinessRuleException("La société " + societe.getNom() + " est inactive.");
        }
        EnginPiste engin = trouver(enginRepository, request.enginId(), "Engin de piste");
        if (engin != null) {
            Ressources.verifierDisponible(engin.getStatut(), "L'engin " + engin.getCode());
            if (repository.enginOccupe(engin.getId(), request.debutPrevu(), request.finPrevue(),
                    exclure(tache.getId()))) {
                throw new BusinessRuleException("L'engin " + engin.getCode()
                        + " est déjà utilisé par une autre tâche sur ce créneau.");
            }
        }
        tache.setEscale(escale);
        tache.setSociete(societe);
        tache.setEngin(engin);
        tache.setTypeTache(Enums.required(TacheSol.Type.class, request.typeTache(), "Type de tâche"));
        tache.setDebutPrevu(request.debutPrevu());
        tache.setFinPrevue(request.finPrevue());
    }

    /** POST /api/operations/taches-sol/{id}/statut */
    @Transactional
    public TacheResponse changerStatut(Long id, ChangementStatutRequest request) {
        TacheSol tache = findEntity(id);
        TacheSol.Statut nouveau = Enums.required(TacheSol.Statut.class, request.statut(), "Statut de tâche");
        TacheSol.Statut actuel = tache.getStatut();
        boolean permis = switch (actuel) {
            case PLANIFIEE -> nouveau == TacheSol.Statut.EN_COURS || nouveau == TacheSol.Statut.ANNULEE;
            case EN_COURS -> nouveau == TacheSol.Statut.TERMINEE || nouveau == TacheSol.Statut.ANNULEE;
            case TERMINEE, ANNULEE -> false;
        };
        if (!permis) {
            throw new BusinessRuleException("Changement impossible : " + actuel + " → " + nouveau + ".");
        }
        tache.setStatut(nouveau);
        return toResponse(tache);
    }

    @Override
    protected TacheResponse toResponse(TacheSol entity) {
        return TacheResponse.from(entity);
    }
}
