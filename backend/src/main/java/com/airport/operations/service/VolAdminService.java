package com.airport.operations.service;

import com.airport.common.crud.ChangementStatutRequest;
import com.airport.common.crud.CrudService;
import com.airport.common.exception.BusinessRuleException;
import com.airport.common.util.CurrentUser;
import com.airport.common.util.Enums;
import com.airport.common.util.Textes;
import com.airport.operations.dto.VolAdminDto.MouvementResponse;
import com.airport.operations.dto.VolAdminDto.Request;
import com.airport.operations.dto.VolAdminDto.Response;
import com.airport.operations.entity.Avion;
import com.airport.operations.entity.CompagnieAerienne;
import com.airport.operations.entity.MouvementVol;
import com.airport.operations.entity.StatutVol;
import com.airport.operations.entity.Vol;
import com.airport.operations.repository.AffectationPorteVolRepository;
import com.airport.operations.repository.AvionRepository;
import com.airport.operations.repository.CompagnieAerienneRepository;
import com.airport.operations.repository.MouvementVolRepository;
import com.airport.operations.repository.VolRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Flights for operations: create, edit, change status, delete.
 *
 * Rules:
 *  - schedule: arrival after departure, flight shorter than 20 hours;
 *  - the aircraft must be in service, belong to the flight's airline and have enough seats;
 *  - one aircraft cannot fly two incompatible flights: between two flights it needs
 *    at least ROTATION_MINIMUM on the ground;
 *  - status changes follow StatutVol.peutPasserA() and are written in mouvement_vol;
 *  - the capacity cannot change once the passenger module has generated the seats;
 *  - a flight with reservations cannot be deleted (cancel it instead).
 */
@Service
public class VolAdminService extends CrudService<Vol, Request, Response> {

    /** Minimum time on the ground between two flights of the same aircraft. */
    public static final Duration ROTATION_MINIMUM = Duration.ofMinutes(45);
    static final Duration DUREE_MAXIMUM = Duration.ofHours(20);

    private final VolRepository volRepository;
    private final CompagnieAerienneRepository compagnieRepository;
    private final AvionRepository avionRepository;
    private final MouvementVolRepository mouvementRepository;
    private final AffectationPorteVolRepository affectationPorteRepository;
    private final Clock clock;

    public VolAdminService(VolRepository volRepository, CompagnieAerienneRepository compagnieRepository,
                           AvionRepository avionRepository, MouvementVolRepository mouvementRepository,
                           AffectationPorteVolRepository affectationPorteRepository, Clock clock) {
        this.volRepository = volRepository;
        this.compagnieRepository = compagnieRepository;
        this.avionRepository = avionRepository;
        this.mouvementRepository = mouvementRepository;
        this.affectationPorteRepository = affectationPorteRepository;
        this.clock = clock;
    }

    @Override protected JpaRepository<Vol, Long> repository() { return volRepository; }
    @Override protected String resourceName() { return "Vol"; }
    @Override protected Vol newEntity() { return new Vol(); }

    /** Filters: ?date=2026-11-28 (departure day), ?statut=RETARDE, ?compagnieId=1. */
    @Override
    protected List<Vol> search(Map<String, String> filters) {
        String date = filter(filters, "date");
        LocalDate jour = date != null ? LocalDate.parse(date) : null;
        String statut = filter(filters, "statut");
        Long compagnieId = filterLong(filters, "compagnieId");
        return volRepository.findAllWithDetails().stream()
                .filter(v -> jour == null || v.getDateHeureDepart().toLocalDate().equals(jour))
                .filter(v -> statut == null || v.getStatut().name().equals(statut))
                .filter(v -> compagnieId == null || Objects.equals(v.getCompagnie().getId(), compagnieId))
                .toList();
    }

    @Override
    protected Response toResponse(Vol vol) {
        String porte = vol.getId() == null ? null : affectationPorteRepository
                .findFirstByVolIdOrderByDebutDesc(vol.getId())
                .map(a -> a.getPorte().getCode())
                .orElse(null);
        long reservations = vol.getId() == null ? 0 : volRepository.countReservations(vol.getId());
        return Response.from(vol, porte, reservations);
    }

    @Override
    @Transactional
    public Response create(Request request) {
        Response created = super.create(request);
        journaliser(findEntity(created.id()), MouvementVol.Type.CREATION, null, StatutVol.PROGRAMME,
                "Vol créé");
        return created;
    }

    @Override
    protected void apply(Request request, Vol vol) {
        verifierHoraires(request.dateHeureDepart(), request.dateHeureArrivee());

        CompagnieAerienne compagnie = trouver(compagnieRepository, request.compagnieId(), "Compagnie");
        if (!Boolean.TRUE.equals(compagnie.getActif())) {
            throw new BusinessRuleException("La compagnie " + compagnie.getNom() + " est inactive.");
        }
        if (vol.getId() != null && !Objects.equals(vol.getCapacite(), request.capacite())
                && volRepository.countSieges(vol.getId()) > 0) {
            throw new BusinessRuleException(
                    "La capacité ne peut plus changer : le plan de cabine de ce vol est déjà utilisé.");
        }

        Avion avion = trouver(avionRepository, request.avionId(), "Avion");
        if (avion != null) {
            verifierAvion(avion, compagnie, request.capacite());
            verifierRotation(avion, request.dateHeureDepart(), request.dateHeureArrivee(), vol.getId());
        }

        boolean horaireChange = vol.getId() != null
                && (!request.dateHeureDepart().equals(vol.getDateHeureDepart())
                || !request.dateHeureArrivee().equals(vol.getDateHeureArrivee()));
        boolean avionChange = vol.getId() != null
                && !Objects.equals(vol.getAvion() != null ? vol.getAvion().getId() : null, request.avionId());

        vol.setNumeroVol(Textes.majuscules(request.numeroVol()));
        vol.setCompagnie(compagnie);
        vol.setAvion(avion);
        vol.setAeroportDepart(request.aeroportDepart().trim());
        vol.setAeroportArrivee(request.aeroportArrivee().trim());
        vol.setDateHeureDepart(request.dateHeureDepart());
        vol.setDateHeureArrivee(request.dateHeureArrivee());
        vol.setCapacite(request.capacite());

        if (horaireChange) {
            journaliser(vol, MouvementVol.Type.HORAIRE, null, null,
                    "Nouveaux horaires : départ " + request.dateHeureDepart());
        }
        if (avionChange) {
            journaliser(vol, MouvementVol.Type.AVION, null, null,
                    "Avion : " + (avion != null ? avion.getImmatriculation() : "aucun"));
        }
    }

    /** POST /api/operations/vols/{id}/statut */
    @Transactional
    public Response changerStatut(Long id, ChangementStatutRequest request) {
        Vol vol = findEntity(id);
        StatutVol nouveau = Enums.required(StatutVol.class, request.statut(), "Statut de vol");
        StatutVol ancien = vol.getStatut();
        if (!ancien.peutPasserA(nouveau)) {
            throw new BusinessRuleException("Changement de statut impossible : " + ancien + " → " + nouveau + ".");
        }
        LocalDateTime maintenant = LocalDateTime.now(clock);
        if (nouveau == StatutVol.PARTI && vol.getDateHeureDepartReelle() == null) {
            vol.setDateHeureDepartReelle(maintenant);
        }
        if (nouveau == StatutVol.ARRIVE && vol.getDateHeureArriveeReelle() == null) {
            vol.setDateHeureArriveeReelle(maintenant);
        }
        vol.setStatut(nouveau);
        journaliser(vol, MouvementVol.Type.STATUT, ancien, nouveau, Textes.nettoyer(request.commentaire()));
        return toResponse(vol);
    }

    @Override
    protected void beforeDelete(Vol vol) {
        if (volRepository.countReservations(vol.getId()) > 0) {
            throw new BusinessRuleException("Ce vol a des réservations : annulez-le au lieu de le supprimer.");
        }
    }

    /** GET /api/operations/mouvements?volId=3 : the history of one flight, or of all flights. */
    public List<MouvementResponse> mouvements(Long volId) {
        return mouvementRepository.findAllWithVol().stream()
                .filter(m -> volId == null || Objects.equals(m.getVol().getId(), volId))
                .map(MouvementResponse::from)
                .toList();
    }

    // ---------- rules (package-private for the unit tests) ----------

    static void verifierHoraires(LocalDateTime depart, LocalDateTime arrivee) {
        if (!arrivee.isAfter(depart)) {
            throw new BusinessRuleException("L'arrivée doit être après le départ.");
        }
        if (Duration.between(depart, arrivee).compareTo(DUREE_MAXIMUM) > 0) {
            throw new BusinessRuleException("Un vol ne peut pas durer plus de 20 heures.");
        }
    }

    static void verifierAvion(Avion avion, CompagnieAerienne compagnie, int capacite) {
        if (avion.getStatut() != Avion.Statut.EN_SERVICE) {
            throw new BusinessRuleException("L'avion " + avion.getImmatriculation() + " n'est pas en service.");
        }
        if (!Objects.equals(avion.getCompagnie().getId(), compagnie.getId())) {
            throw new BusinessRuleException("L'avion " + avion.getImmatriculation()
                    + " n'appartient pas à la compagnie " + compagnie.getNom() + ".");
        }
        int places = avion.getModele().capaciteTotale();
        if (capacite > places) {
            throw new BusinessRuleException("Capacité trop grande : l'avion " + avion.getImmatriculation()
                    + " n'a que " + places + " sièges.");
        }
    }

    /** The aircraft must stay on the ground ROTATION_MINIMUM before and after this flight. */
    private void verifierRotation(Avion avion, LocalDateTime depart, LocalDateTime arrivee, Long volId) {
        List<Vol> conflits = volRepository.volsIncompatibles(avion.getId(),
                depart.minus(ROTATION_MINIMUM), arrivee.plus(ROTATION_MINIMUM), exclure(volId));
        if (!conflits.isEmpty()) {
            Vol autre = conflits.get(0);
            throw new BusinessRuleException("L'avion " + avion.getImmatriculation() + " assure déjà le vol "
                    + autre.getNumeroVol() + " (" + autre.getDateHeureDepart() + " → " + autre.getDateHeureArrivee()
                    + ") : il faut au moins " + ROTATION_MINIMUM.toMinutes() + " min entre deux vols.");
        }
    }

    private void journaliser(Vol vol, MouvementVol.Type type, StatutVol ancien, StatutVol nouveau,
                             String commentaire) {
        if (vol.getId() == null) {
            return; // creation: logged after the first save (see create)
        }
        MouvementVol mouvement = new MouvementVol();
        mouvement.setVol(vol);
        mouvement.setTypeMouvement(type);
        mouvement.setAncienStatut(ancien);
        mouvement.setNouveauStatut(nouveau);
        mouvement.setDateHeure(LocalDateTime.now(clock));
        mouvement.setCommentaire(commentaire);
        mouvement.setAuteur(CurrentUser.email());
        mouvementRepository.save(mouvement);
    }
}
