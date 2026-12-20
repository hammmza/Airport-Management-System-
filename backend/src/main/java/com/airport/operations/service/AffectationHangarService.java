package com.airport.operations.service;

import com.airport.common.crud.CrudService;
import com.airport.common.exception.BusinessRuleException;
import com.airport.common.util.Periodes;
import com.airport.common.util.Textes;
import com.airport.operations.dto.AffectationDto.HangarRequest;
import com.airport.operations.dto.AffectationDto.HangarResponse;
import com.airport.operations.entity.AffectationHangar;
import com.airport.operations.entity.Avion;
import com.airport.operations.entity.Hangar;
import com.airport.operations.repository.AffectationHangarRepository;
import com.airport.operations.repository.AvionRepository;
import com.airport.operations.repository.HangarRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

/**
 * Aircraft in a hangar. A hangar holds several aircraft: the number of aircraft present
 * at the same time cannot exceed its capacity. An aircraft is in one hangar at a time.
 */
@Service
public class AffectationHangarService extends CrudService<AffectationHangar, HangarRequest, HangarResponse> {

    private final AffectationHangarRepository repository;
    private final HangarRepository hangarRepository;
    private final AvionRepository avionRepository;

    public AffectationHangarService(AffectationHangarRepository repository, HangarRepository hangarRepository,
                                    AvionRepository avionRepository) {
        this.repository = repository;
        this.hangarRepository = hangarRepository;
        this.avionRepository = avionRepository;
    }

    @Override protected JpaRepository<AffectationHangar, Long> repository() { return repository; }
    @Override protected String resourceName() { return "Affectation de hangar"; }
    @Override protected AffectationHangar newEntity() { return new AffectationHangar(); }
    @Override protected Sort sort() { return Sort.by(Sort.Direction.DESC, "debut"); }

    @Override
    protected void apply(HangarRequest request, AffectationHangar affectation) {
        Hangar hangar = trouver(hangarRepository, request.hangarId(), "Hangar");
        Avion avion = trouver(avionRepository, request.avionId(), "Avion");
        Ressources.verifierDisponible(hangar.getStatut(), "Le hangar " + hangar.getCode());
        Periodes.verifierOrdre(request.debut(), request.fin(), "Séjour en hangar");

        Long exclure = exclure(affectation.getId());
        long presents = repository.occupation(hangar.getId(), request.debut(), request.fin(), exclure);
        if (presents >= hangar.getCapaciteAvions()) {
            throw new BusinessRuleException("Le hangar " + hangar.getCode() + " est complet sur ce créneau ("
                    + hangar.getCapaciteAvions() + " avion(s) maximum).");
        }
        if (repository.avionDejaEnHangar(avion.getId(), request.debut(), request.fin(), exclure)) {
            throw new BusinessRuleException("L'avion " + avion.getImmatriculation()
                    + " est déjà dans un hangar pendant ce créneau.");
        }
        affectation.setHangar(hangar);
        affectation.setAvion(avion);
        affectation.setDebut(request.debut());
        affectation.setFin(request.fin());
        affectation.setMotif(Textes.nettoyer(request.motif()));
    }

    @Override
    protected HangarResponse toResponse(AffectationHangar entity) {
        return HangarResponse.from(entity);
    }
}
