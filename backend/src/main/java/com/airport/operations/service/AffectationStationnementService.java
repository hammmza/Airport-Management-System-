package com.airport.operations.service;

import com.airport.common.crud.CrudService;
import com.airport.common.exception.BusinessRuleException;
import com.airport.common.util.Periodes;
import com.airport.operations.dto.AffectationDto.StationnementRequest;
import com.airport.operations.dto.AffectationDto.StationnementResponse;
import com.airport.operations.entity.AffectationStationnement;
import com.airport.operations.entity.Avion;
import com.airport.operations.entity.PosteStationnement;
import com.airport.operations.entity.Vol;
import com.airport.operations.repository.AffectationStationnementRepository;
import com.airport.operations.repository.AvionRepository;
import com.airport.operations.repository.PosteStationnementRepository;
import com.airport.operations.repository.VolRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Aircraft parked on a stand. Rules: the stand is available; it holds one aircraft at a time
 * (no overlap); an aircraft is not parked on two stands at once; the flight, if given,
 * is operated by this aircraft.
 */
@Service
public class AffectationStationnementService
        extends CrudService<AffectationStationnement, StationnementRequest, StationnementResponse> {

    private final AffectationStationnementRepository repository;
    private final PosteStationnementRepository posteRepository;
    private final AvionRepository avionRepository;
    private final VolRepository volRepository;

    public AffectationStationnementService(AffectationStationnementRepository repository,
                                           PosteStationnementRepository posteRepository,
                                           AvionRepository avionRepository, VolRepository volRepository) {
        this.repository = repository;
        this.posteRepository = posteRepository;
        this.avionRepository = avionRepository;
        this.volRepository = volRepository;
    }

    @Override protected JpaRepository<AffectationStationnement, Long> repository() { return repository; }
    @Override protected String resourceName() { return "Affectation de stationnement"; }
    @Override protected AffectationStationnement newEntity() { return new AffectationStationnement(); }
    @Override protected Sort sort() { return Sort.by(Sort.Direction.DESC, "debut"); }

    @Override
    protected List<AffectationStationnement> search(Map<String, String> filters) {
        Long posteId = filterLong(filters, "posteId");
        return repository.findAll(sort()).stream()
                .filter(a -> posteId == null || Objects.equals(a.getPoste().getId(), posteId))
                .toList();
    }

    @Override
    protected void apply(StationnementRequest request, AffectationStationnement affectation) {
        PosteStationnement poste = trouver(posteRepository, request.posteId(), "Poste de stationnement");
        Avion avion = trouver(avionRepository, request.avionId(), "Avion");
        Vol vol = trouver(volRepository, request.volId(), "Vol");
        Ressources.verifierDisponible(poste.getStatut(), "Le poste " + poste.getCode());
        Periodes.verifierOrdre(request.debut(), request.fin(), "Stationnement");

        if (vol != null && (vol.getAvion() == null || !Objects.equals(vol.getAvion().getId(), avion.getId()))) {
            throw new BusinessRuleException("Le vol " + vol.getNumeroVol() + " n'est pas assuré par l'avion "
                    + avion.getImmatriculation() + ".");
        }
        Long exclure = exclure(affectation.getId());
        if (repository.posteOccupe(poste.getId(), request.debut(), request.fin(), exclure)) {
            throw new BusinessRuleException("Le poste " + poste.getCode() + " est déjà occupé sur ce créneau.");
        }
        if (repository.avionDejaStationne(avion.getId(), request.debut(), request.fin(), exclure)) {
            throw new BusinessRuleException("L'avion " + avion.getImmatriculation()
                    + " est déjà stationné sur un autre poste pendant ce créneau.");
        }
        affectation.setPoste(poste);
        affectation.setAvion(avion);
        affectation.setVol(vol);
        affectation.setDebut(request.debut());
        affectation.setFin(request.fin());
    }

    @Override
    protected StationnementResponse toResponse(AffectationStationnement entity) {
        return StationnementResponse.from(entity);
    }
}
