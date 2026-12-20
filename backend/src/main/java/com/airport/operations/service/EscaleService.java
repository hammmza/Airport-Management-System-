package com.airport.operations.service;

import com.airport.common.crud.ChangementStatutRequest;
import com.airport.common.crud.CrudService;
import com.airport.common.exception.BusinessRuleException;
import com.airport.common.util.Enums;
import com.airport.common.util.Periodes;
import com.airport.operations.dto.SolDto.EscaleRequest;
import com.airport.operations.dto.SolDto.EscaleResponse;
import com.airport.operations.entity.Avion;
import com.airport.operations.entity.EscaleAvion;
import com.airport.operations.entity.Vol;
import com.airport.operations.repository.AvionRepository;
import com.airport.operations.repository.EscaleAvionRepository;
import com.airport.operations.repository.PosteStationnementRepository;
import com.airport.operations.repository.VolRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Turnarounds. Rules: departure after arrival; the arriving and departing flights, when given,
 * are operated by this aircraft; the arriving flight lands before the departing one leaves.
 * Status: PREVUE -> EN_COURS -> TERMINEE, or ANNULEE (from PREVUE or EN_COURS).
 */
@Service
public class EscaleService extends CrudService<EscaleAvion, EscaleRequest, EscaleResponse> {

    private final EscaleAvionRepository repository;
    private final AvionRepository avionRepository;
    private final VolRepository volRepository;
    private final PosteStationnementRepository posteRepository;

    public EscaleService(EscaleAvionRepository repository, AvionRepository avionRepository,
                         VolRepository volRepository, PosteStationnementRepository posteRepository) {
        this.repository = repository;
        this.avionRepository = avionRepository;
        this.volRepository = volRepository;
        this.posteRepository = posteRepository;
    }

    @Override protected JpaRepository<EscaleAvion, Long> repository() { return repository; }
    @Override protected String resourceName() { return "Escale"; }
    @Override protected EscaleAvion newEntity() { return new EscaleAvion(); }
    @Override protected Sort sort() { return Sort.by(Sort.Direction.DESC, "arriveePrevue"); }

    @Override
    protected List<EscaleAvion> search(Map<String, String> filters) {
        String statut = filter(filters, "statut");
        return repository.findAll(sort()).stream()
                .filter(e -> statut == null || e.getStatut().name().equals(statut))
                .toList();
    }

    @Override
    protected void apply(EscaleRequest request, EscaleAvion escale) {
        Periodes.verifierOrdre(request.arriveePrevue(), request.departPrevu(), "Escale");
        Avion avion = trouver(avionRepository, request.avionId(), "Avion");
        Vol arrivee = trouver(volRepository, request.volArriveeId(), "Vol d'arrivée");
        Vol depart = trouver(volRepository, request.volDepartId(), "Vol de départ");
        verifierVol(arrivee, avion);
        verifierVol(depart, avion);
        if (arrivee != null && depart != null
                && !arrivee.getDateHeureArrivee().isBefore(depart.getDateHeureDepart())) {
            throw new BusinessRuleException("Le vol d'arrivée doit atterrir avant le départ du vol suivant.");
        }
        escale.setAvion(avion);
        escale.setVolArrivee(arrivee);
        escale.setVolDepart(depart);
        escale.setPoste(trouver(posteRepository, request.posteId(), "Poste de stationnement"));
        escale.setArriveePrevue(request.arriveePrevue());
        escale.setDepartPrevu(request.departPrevu());
    }

    /** POST /api/operations/escales/{id}/statut */
    @Transactional
    public EscaleResponse changerStatut(Long id, ChangementStatutRequest request) {
        EscaleAvion escale = findEntity(id);
        EscaleAvion.Statut nouveau = Enums.required(EscaleAvion.Statut.class, request.statut(), "Statut d'escale");
        if (!transitionPermise(escale.getStatut(), nouveau)) {
            throw new BusinessRuleException("Changement impossible : " + escale.getStatut() + " → " + nouveau + ".");
        }
        escale.setStatut(nouveau);
        return toResponse(escale);
    }

    static boolean transitionPermise(EscaleAvion.Statut actuel, EscaleAvion.Statut nouveau) {
        Set<EscaleAvion.Statut> permis = switch (actuel) {
            case PREVUE -> EnumSet.of(EscaleAvion.Statut.EN_COURS, EscaleAvion.Statut.ANNULEE);
            case EN_COURS -> EnumSet.of(EscaleAvion.Statut.TERMINEE, EscaleAvion.Statut.ANNULEE);
            case TERMINEE, ANNULEE -> EnumSet.noneOf(EscaleAvion.Statut.class);
        };
        return permis.contains(nouveau);
    }

    private static void verifierVol(Vol vol, Avion avion) {
        if (vol != null && (vol.getAvion() == null || !Objects.equals(vol.getAvion().getId(), avion.getId()))) {
            throw new BusinessRuleException("Le vol " + vol.getNumeroVol() + " n'est pas assuré par l'avion "
                    + avion.getImmatriculation() + ".");
        }
    }

    @Override
    protected EscaleResponse toResponse(EscaleAvion entity) {
        return EscaleResponse.from(entity);
    }
}
