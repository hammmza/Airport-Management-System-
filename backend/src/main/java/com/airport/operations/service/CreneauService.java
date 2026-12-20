package com.airport.operations.service;

import com.airport.common.crud.CrudService;
import com.airport.common.exception.BusinessRuleException;
import com.airport.common.util.Enums;
import com.airport.common.util.Periodes;
import com.airport.operations.dto.AffectationDto.CreneauRequest;
import com.airport.operations.dto.AffectationDto.CreneauResponse;
import com.airport.operations.entity.CreneauVol;
import com.airport.operations.entity.Piste;
import com.airport.operations.entity.StatutVol;
import com.airport.operations.entity.Vol;
import com.airport.operations.repository.CreneauVolRepository;
import com.airport.operations.repository.PisteRepository;
import com.airport.operations.repository.VolRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Runway slots. Default slot: take-off = [departure, departure + 5 min];
 * landing = [arrival - 5 min, arrival]. Two slots cannot overlap on the same runway.
 */
@Service
public class CreneauService extends CrudService<CreneauVol, CreneauRequest, CreneauResponse> {

    static final long DUREE_CRENEAU_MINUTES = 5;

    private final CreneauVolRepository repository;
    private final PisteRepository pisteRepository;
    private final VolRepository volRepository;

    public CreneauService(CreneauVolRepository repository, PisteRepository pisteRepository,
                          VolRepository volRepository) {
        this.repository = repository;
        this.pisteRepository = pisteRepository;
        this.volRepository = volRepository;
    }

    @Override protected JpaRepository<CreneauVol, Long> repository() { return repository; }
    @Override protected String resourceName() { return "Créneau"; }
    @Override protected CreneauVol newEntity() { return new CreneauVol(); }
    @Override protected Sort sort() { return Sort.by("debut"); }

    /** Filters: ?pisteId=1, ?date=2026-11-28. */
    @Override
    protected List<CreneauVol> search(Map<String, String> filters) {
        Long pisteId = filterLong(filters, "pisteId");
        String date = filter(filters, "date");
        LocalDate jour = date != null ? LocalDate.parse(date) : null;
        return repository.findAll(sort()).stream()
                .filter(c -> pisteId == null || Objects.equals(c.getPiste().getId(), pisteId))
                .filter(c -> jour == null || c.getDebut().toLocalDate().equals(jour))
                .toList();
    }

    @Override
    protected void apply(CreneauRequest request, CreneauVol creneau) {
        Vol vol = trouver(volRepository, request.volId(), "Vol");
        if (vol.getStatut() == StatutVol.ANNULE) {
            throw new BusinessRuleException("Le vol " + vol.getNumeroVol() + " est annulé.");
        }
        Piste piste = trouver(pisteRepository, request.pisteId(), "Piste");
        Ressources.verifierDisponible(piste.getStatut(), "La piste " + piste.getCode());
        CreneauVol.TypeMouvement type =
                Enums.required(CreneauVol.TypeMouvement.class, request.typeMouvement(), "Type de mouvement");

        LocalDateTime debut = request.debut();
        LocalDateTime fin = request.fin();
        if (debut == null || fin == null) {
            if (type == CreneauVol.TypeMouvement.DECOLLAGE) {
                debut = vol.getDateHeureDepart();
                fin = debut.plusMinutes(DUREE_CRENEAU_MINUTES);
            } else {
                fin = vol.getDateHeureArrivee();
                debut = fin.minusMinutes(DUREE_CRENEAU_MINUTES);
            }
        }
        Periodes.verifierOrdre(debut, fin, "Créneau de piste");
        if (repository.chevauchement(piste.getId(), debut, fin, exclure(creneau.getId()))) {
            throw new BusinessRuleException("La piste " + piste.getCode() + " a déjà un créneau entre "
                    + debut + " et " + fin + ".");
        }
        creneau.setVol(vol);
        creneau.setPiste(piste);
        creneau.setTypeMouvement(type);
        creneau.setDebut(debut);
        creneau.setFin(fin);
    }

    @Override
    protected CreneauResponse toResponse(CreneauVol entity) {
        return CreneauResponse.from(entity);
    }
}
