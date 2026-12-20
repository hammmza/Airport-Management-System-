package com.airport.operations.service;

import com.airport.common.crud.CrudService;
import com.airport.common.util.Textes;
import com.airport.common.util.Enums;
import com.airport.operations.dto.FlotteDto.AvionRequest;
import com.airport.operations.dto.FlotteDto.AvionResponse;
import com.airport.operations.entity.Avion;
import com.airport.operations.repository.AvionRepository;
import com.airport.operations.repository.CompagnieAerienneRepository;
import com.airport.operations.repository.ModeleAvionRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Aircraft. Filters: ?compagnieId=1&statut=EN_SERVICE. */
@Service
public class AvionService extends CrudService<Avion, AvionRequest, AvionResponse> {

    private final AvionRepository repository;
    private final ModeleAvionRepository modeleRepository;
    private final CompagnieAerienneRepository compagnieRepository;

    public AvionService(AvionRepository repository, ModeleAvionRepository modeleRepository,
                        CompagnieAerienneRepository compagnieRepository) {
        this.repository = repository;
        this.modeleRepository = modeleRepository;
        this.compagnieRepository = compagnieRepository;
    }

    @Override protected JpaRepository<Avion, Long> repository() { return repository; }
    @Override protected String resourceName() { return "Avion"; }
    @Override protected Avion newEntity() { return new Avion(); }
    @Override protected Sort sort() { return Sort.by("immatriculation"); }

    @Override
    protected List<Avion> search(Map<String, String> filters) {
        Long compagnieId = filterLong(filters, "compagnieId");
        String statut = filter(filters, "statut");
        return repository.findAll(sort()).stream()
                .filter(a -> compagnieId == null || Objects.equals(a.getCompagnie().getId(), compagnieId))
                .filter(a -> statut == null || a.getStatut().name().equals(statut))
                .toList();
    }

    @Override
    protected void apply(AvionRequest request, Avion entity) {
        entity.setImmatriculation(Textes.majuscules(request.immatriculation()));
        entity.setModele(trouver(modeleRepository, request.modeleId(), "Modèle d'avion"));
        entity.setCompagnie(trouver(compagnieRepository, request.compagnieId(), "Compagnie"));
        entity.setDateMiseService(request.dateMiseService());
        Avion.Statut statut = Enums.parse(Avion.Statut.class, request.statut(), "Statut d'avion");
        entity.setStatut(statut != null ? statut : Avion.Statut.EN_SERVICE);
    }

    @Override
    protected AvionResponse toResponse(Avion entity) {
        return AvionResponse.from(entity);
    }
}
