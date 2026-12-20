package com.airport.operations.service;

import com.airport.common.crud.CrudService;
import com.airport.common.util.Enums;
import com.airport.common.util.Textes;
import com.airport.operations.dto.SolDto.MembreRequest;
import com.airport.operations.dto.SolDto.MembreResponse;
import com.airport.operations.entity.MembreEquipage;
import com.airport.operations.repository.CompagnieAerienneRepository;
import com.airport.operations.repository.MembreEquipageRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Pilots and cabin crew. Filter: ?compagnieId=1. */
@Service
public class MembreEquipageService extends CrudService<MembreEquipage, MembreRequest, MembreResponse> {

    private final MembreEquipageRepository repository;
    private final CompagnieAerienneRepository compagnieRepository;

    public MembreEquipageService(MembreEquipageRepository repository,
                                 CompagnieAerienneRepository compagnieRepository) {
        this.repository = repository;
        this.compagnieRepository = compagnieRepository;
    }

    @Override protected JpaRepository<MembreEquipage, Long> repository() { return repository; }
    @Override protected String resourceName() { return "Membre d'équipage"; }
    @Override protected MembreEquipage newEntity() { return new MembreEquipage(); }
    @Override protected Sort sort() { return Sort.by("nom", "prenom"); }

    @Override
    protected List<MembreEquipage> search(Map<String, String> filters) {
        Long compagnieId = filterLong(filters, "compagnieId");
        return repository.findAll(sort()).stream()
                .filter(m -> compagnieId == null || Objects.equals(m.getCompagnie().getId(), compagnieId))
                .toList();
    }

    @Override
    protected void apply(MembreRequest request, MembreEquipage entity) {
        entity.setMatricule(Textes.majuscules(request.matricule()));
        entity.setNom(request.nom().trim());
        entity.setPrenom(request.prenom().trim());
        entity.setFonction(Enums.required(MembreEquipage.Fonction.class, request.fonction(), "Fonction"));
        entity.setCompagnie(trouver(compagnieRepository, request.compagnieId(), "Compagnie"));
        entity.setNumeroLicence(Textes.nettoyer(request.numeroLicence()));
        entity.setActif(request.actif() == null || request.actif());
    }

    @Override
    protected MembreResponse toResponse(MembreEquipage entity) {
        return MembreResponse.from(entity);
    }
}
