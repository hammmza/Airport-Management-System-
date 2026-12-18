package com.airport.operations.service;

import com.airport.common.crud.CrudService;
import com.airport.common.exception.BusinessRuleException;
import com.airport.operations.dto.AffectationDto.EquipageRequest;
import com.airport.operations.dto.AffectationDto.EquipageResponse;
import com.airport.operations.entity.EquipageVol;
import com.airport.operations.entity.MembreEquipage;
import com.airport.operations.entity.StatutVol;
import com.airport.operations.entity.Vol;
import com.airport.operations.repository.EquipageVolRepository;
import com.airport.operations.repository.MembreEquipageRepository;
import com.airport.operations.repository.VolRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Crew of a flight. Rules: the member is active and works for the flight's airline;
 * a member is not assigned twice to the same flight, nor to two overlapping flights.
 */
@Service
public class EquipageVolService extends CrudService<EquipageVol, EquipageRequest, EquipageResponse> {

    private final EquipageVolRepository repository;
    private final VolRepository volRepository;
    private final MembreEquipageRepository membreRepository;

    public EquipageVolService(EquipageVolRepository repository, VolRepository volRepository,
                              MembreEquipageRepository membreRepository) {
        this.repository = repository;
        this.volRepository = volRepository;
        this.membreRepository = membreRepository;
    }

    @Override protected JpaRepository<EquipageVol, Long> repository() { return repository; }
    @Override protected String resourceName() { return "Affectation d'équipage"; }
    @Override protected EquipageVol newEntity() { return new EquipageVol(); }

    @Override
    protected List<EquipageVol> search(Map<String, String> filters) {
        Long volId = filterLong(filters, "volId");
        return repository.findAll(sort()).stream()
                .filter(e -> volId == null || Objects.equals(e.getVol().getId(), volId))
                .toList();
    }

    @Override
    protected void apply(EquipageRequest request, EquipageVol equipage) {
        Vol vol = trouver(volRepository, request.volId(), "Vol");
        MembreEquipage membre = trouver(membreRepository, request.membreId(), "Membre d'équipage");
        if (vol.getStatut() == StatutVol.ANNULE) {
            throw new BusinessRuleException("Le vol " + vol.getNumeroVol() + " est annulé.");
        }
        if (!Boolean.TRUE.equals(membre.getActif())) {
            throw new BusinessRuleException(membre.getPrenom() + " " + membre.getNom() + " n'est plus actif.");
        }
        if (!Objects.equals(membre.getCompagnie().getId(), vol.getCompagnie().getId())) {
            throw new BusinessRuleException(membre.getPrenom() + " " + membre.getNom()
                    + " ne travaille pas pour la compagnie de ce vol.");
        }
        boolean memeLigne = equipage.getId() != null && Objects.equals(equipage.getVol().getId(), vol.getId())
                && Objects.equals(equipage.getMembre().getId(), membre.getId());
        if (!memeLigne && repository.existsByVolIdAndMembreId(vol.getId(), membre.getId())) {
            throw new BusinessRuleException("Ce membre fait déjà partie de l'équipage du vol.");
        }
        if (repository.membreOccupe(membre.getId(), vol.getId(), vol.getDateHeureDepart(),
                vol.getDateHeureArrivee())) {
            throw new BusinessRuleException(membre.getPrenom() + " " + membre.getNom()
                    + " est déjà affecté(e) à un autre vol sur ces horaires.");
        }
        equipage.setVol(vol);
        equipage.setMembre(membre);
    }

    @Override
    protected EquipageResponse toResponse(EquipageVol entity) {
        return EquipageResponse.from(entity);
    }
}
