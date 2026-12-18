package com.airport.operations.service;

import com.airport.common.crud.CrudService;
import com.airport.common.exception.BusinessRuleException;
import com.airport.common.util.Periodes;
import com.airport.operations.dto.AffectationDto.VolRessourceRequest;
import com.airport.operations.dto.AffectationDto.VolRessourceResponse;
import com.airport.operations.entity.AffectationPeriode;
import com.airport.operations.entity.StatutRessource;
import com.airport.operations.entity.StatutVol;
import com.airport.operations.entity.Vol;
import com.airport.operations.repository.VolRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Common rules of the "flight + resource + time slot" assignments (gate, counter, carousel):
 *  - the flight must not be cancelled, the resource must be available;
 *  - empty debut/fin = the usual window computed from the flight times (fenetreParDefaut);
 *  - the end must be after the start;
 *  - NO OVERLAP: the resource cannot have two assignments whose slots overlap.
 *
 * @param <E> assignment entity
 * @param <R> resource entity (gate, counter, carousel)
 */
public abstract class AffectationVolService<E extends AffectationPeriode, R>
        extends CrudService<E, VolRessourceRequest, VolRessourceResponse> {

    protected final VolRepository volRepository;

    protected AffectationVolService(VolRepository volRepository) {
        this.volRepository = volRepository;
    }

    /** "La porte", "Le comptoir"... used in messages. */
    protected abstract String libelleRessource();

    protected abstract R ressource(Long id);

    protected abstract Long idRessource(R ressource);

    protected abstract String codeRessource(R ressource);

    protected abstract StatutRessource statutRessource(R ressource);

    protected abstract Vol vol(E affectation);

    protected abstract R ressourceDe(E affectation);

    protected abstract void lier(E affectation, Vol vol, R ressource);

    protected abstract boolean chevauchement(Long ressourceId, LocalDateTime debut, LocalDateTime fin,
                                             Long exclureId);

    /** The usual window when the user leaves debut/fin empty: [0] = start, [1] = end. */
    protected abstract LocalDateTime[] fenetreParDefaut(Vol vol);

    /** Every assignment with its flight and resource loaded (one query). */
    protected abstract List<E> tous();

    /** Filters: ?volId=, ?ressourceId=, ?date= (day of the slot start). */
    @Override
    protected List<E> search(Map<String, String> filters) {
        Long volId = filterLong(filters, "volId");
        Long ressourceId = filterLong(filters, "ressourceId");
        String date = filter(filters, "date");
        LocalDate jour = date != null ? LocalDate.parse(date) : null;
        return tous().stream()
                .filter(a -> volId == null || Objects.equals(vol(a).getId(), volId))
                .filter(a -> ressourceId == null || Objects.equals(idRessource(ressourceDe(a)), ressourceId))
                .filter(a -> jour == null || a.getDebut().toLocalDate().equals(jour))
                .toList();
    }

    @Override
    protected void apply(VolRessourceRequest request, E affectation) {
        Vol vol = trouver(volRepository, request.volId(), "Vol");
        if (vol.getStatut() == StatutVol.ANNULE) {
            throw new BusinessRuleException("Le vol " + vol.getNumeroVol() + " est annulé.");
        }
        R ressource = ressource(request.ressourceId());
        String code = codeRessource(ressource);
        Ressources.verifierDisponible(statutRessource(ressource), libelleRessource() + " " + code);

        LocalDateTime[] defaut = fenetreParDefaut(vol);
        LocalDateTime debut = request.debut() != null ? request.debut() : defaut[0];
        LocalDateTime fin = request.fin() != null ? request.fin() : defaut[1];
        Periodes.verifierOrdre(debut, fin, "Créneau");

        if (chevauchement(idRessource(ressource), debut, fin, exclure(affectation.getId()))) {
            throw new BusinessRuleException(libelleRessource() + " " + code
                    + " est déjà affecté(e) à un autre vol sur ce créneau (" + debut + " → " + fin + ").");
        }
        lier(affectation, vol, ressource);
        affectation.setDebut(debut);
        affectation.setFin(fin);
    }

    @Override
    protected VolRessourceResponse toResponse(E affectation) {
        Vol vol = vol(affectation);
        R ressource = ressourceDe(affectation);
        return new VolRessourceResponse(affectation.getId(), vol.getId(), vol.getNumeroVol(),
                vol.getDateHeureDepart(), idRessource(ressource), codeRessource(ressource),
                affectation.getDebut(), affectation.getFin());
    }
}
