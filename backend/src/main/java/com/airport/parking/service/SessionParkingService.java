package com.airport.parking.service;

import com.airport.common.exception.BusinessRuleException;
import com.airport.common.exception.ResourceNotFoundException;
import com.airport.common.util.CodeGenerator;
import com.airport.common.util.Textes;
import com.airport.parking.dto.ParkingDto.EntreeRequest;
import com.airport.parking.dto.ParkingDto.SessionResponse;
import com.airport.parking.dto.ParkingDto.SimulationResponse;
import com.airport.parking.dto.ParkingDto.SortieRequest;
import com.airport.parking.entity.ParkingVoiture;
import com.airport.parking.entity.PlaceParking;
import com.airport.parking.entity.ReservationParking;
import com.airport.parking.entity.SessionParking;
import com.airport.parking.entity.TarifParking;
import com.airport.parking.repository.ParkingVoitureRepository;
import com.airport.parking.repository.PlaceParkingRepository;
import com.airport.parking.repository.ReservationParkingRepository;
import com.airport.parking.repository.SessionParkingRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Entries and exits of the car parks. Rules ("entrées et sorties cohérentes"):
 *  - a vehicle already inside a car park cannot enter again;
 *  - the car park is active and not full (vehicles inside < capacity);
 *  - a chosen space belongs to the car park, is active, free, and not booked by someone else now;
 *  - with a booking: it is confirmed, for this vehicle, and the entry is in its period (1 h early allowed);
 *  - the exit is after the entry and happens once; the fee is computed from the rate (simulation).
 */
@Service
@Transactional(readOnly = true)
public class SessionParkingService {

    static final Duration AVANCE_RESERVATION = Duration.ofHours(1);

    private final SessionParkingRepository repository;
    private final ParkingVoitureRepository parkingRepository;
    private final PlaceParkingRepository placeRepository;
    private final ReservationParkingRepository reservationRepository;
    private final TarifService tarifService;
    private final Clock clock;

    public SessionParkingService(SessionParkingRepository repository, ParkingVoitureRepository parkingRepository,
                                 PlaceParkingRepository placeRepository,
                                 ReservationParkingRepository reservationRepository, TarifService tarifService,
                                 Clock clock) {
        this.repository = repository;
        this.parkingRepository = parkingRepository;
        this.placeRepository = placeRepository;
        this.reservationRepository = reservationRepository;
        this.tarifService = tarifService;
        this.clock = clock;
    }

    /** Filters: ?statut=EN_COURS, ?parkingId=1. */
    public List<SessionResponse> findAll(Map<String, String> filters) {
        String statut = filters.get("statut");
        String parkingId = filters.get("parkingId");
        return repository.findAll(Sort.by(Sort.Direction.DESC, "entree")).stream()
                .filter(s -> statut == null || statut.isBlank() || s.getStatut().name().equals(statut))
                .filter(s -> parkingId == null || parkingId.isBlank()
                        || s.getParking().getId().toString().equals(parkingId))
                .map(SessionResponse::from)
                .toList();
    }

    public SessionResponse findById(Long id) {
        return SessionResponse.from(trouverSession(id));
    }

    @Transactional
    public SessionResponse entree(EntreeRequest request) {
        LocalDateTime entree = request.entree() != null ? request.entree() : LocalDateTime.now(clock);
        String immatriculation = Textes.majuscules(request.immatriculation());
        ParkingVoiture parking = parkingRepository.findById(request.parkingId())
                .orElseThrow(() -> new ResourceNotFoundException("Parking", request.parkingId()));

        if (!Boolean.TRUE.equals(parking.getActif())) {
            throw new BusinessRuleException("Le parking " + parking.getCode() + " est fermé.");
        }
        if (repository.existsByImmatriculationAndStatut(immatriculation, SessionParking.Statut.EN_COURS)) {
            throw new BusinessRuleException("Le véhicule " + immatriculation + " est déjà dans un parking.");
        }
        if (repository.countByParkingIdAndStatut(parking.getId(), SessionParking.Statut.EN_COURS)
                >= parking.getCapacite()) {
            throw new BusinessRuleException("Le parking " + parking.getCode() + " est complet.");
        }

        ReservationParking reservation = null;
        PlaceParking place = null;
        String reference = Textes.majuscules(request.referenceReservation());
        if (reference != null) {
            reservation = reservationRepository.findByReference(reference)
                    .orElseThrow(() -> new ResourceNotFoundException("Réservation " + reference + " introuvable"));
            verifierReservation(reservation, immatriculation, parking, entree);
            place = reservation.getPlace();
        } else if (request.placeId() != null) {
            place = placeRepository.findById(request.placeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Place", request.placeId()));
            verifierPlaceLibre(place, parking, immatriculation, entree);
        }
        if (place != null && repository.existsByPlaceIdAndStatut(place.getId(), SessionParking.Statut.EN_COURS)) {
            throw new BusinessRuleException("La place " + place.getNumero() + " est déjà occupée.");
        }

        SessionParking session = new SessionParking();
        session.setTicket(nouveauTicket());
        session.setParking(parking);
        session.setPlace(place);
        session.setReservation(reservation);
        session.setImmatriculation(immatriculation);
        session.setEntree(entree);
        return SessionResponse.from(repository.save(session));
    }

    @Transactional
    public SessionResponse sortie(Long id, SortieRequest request) {
        SessionParking session = trouverSession(id);
        if (session.getStatut() != SessionParking.Statut.EN_COURS) {
            throw new BusinessRuleException("Le ticket " + session.getTicket() + " est déjà sorti.");
        }
        LocalDateTime sortie = request != null && request.sortie() != null ? request.sortie()
                : LocalDateTime.now(clock);
        if (!sortie.isAfter(session.getEntree())) {
            throw new BusinessRuleException("La sortie doit être après l'entrée (" + session.getEntree() + ").");
        }
        TarifParking tarif = tarifService.tarifDu(session.getParking().getId(), session.getEntree().toLocalDate())
                .orElseThrow(() -> new BusinessRuleException(
                        "Aucun tarif en vigueur pour le parking " + session.getParking().getCode() + "."));
        session.setSortie(sortie);
        session.setMontant(FraisStationnement.calculer(tarif, session.getEntree(), sortie));
        session.setStatut(SessionParking.Statut.TERMINEE);
        if (session.getReservation() != null) {
            session.getReservation().setStatut(ReservationParking.Statut.TERMINEE);
        }
        return SessionResponse.from(session);
    }

    /** Fee of a planned stay, without recording anything. */
    public SimulationResponse simuler(Long parkingId, LocalDateTime entree, LocalDateTime sortie) {
        if (!sortie.isAfter(entree)) {
            throw new BusinessRuleException("La sortie doit être après l'entrée.");
        }
        TarifParking tarif = tarifService.tarifDu(parkingId, entree.toLocalDate())
                .orElseThrow(() -> new BusinessRuleException("Aucun tarif en vigueur pour ce parking."));
        return new SimulationResponse(parkingId, tarif.getLibelle(), Duration.between(entree, sortie).toMinutes(),
                FraisStationnement.calculer(tarif, entree, sortie));
    }

    private void verifierReservation(ReservationParking reservation, String immatriculation,
                                     ParkingVoiture parking, LocalDateTime entree) {
        if (reservation.getStatut() != ReservationParking.Statut.CONFIRMEE) {
            throw new BusinessRuleException("La réservation " + reservation.getReference() + " n'est pas active.");
        }
        if (!reservation.getImmatriculation().equals(immatriculation)) {
            throw new BusinessRuleException("La réservation " + reservation.getReference()
                    + " est pour le véhicule " + reservation.getImmatriculation() + ".");
        }
        if (!Objects.equals(reservation.getPlace().getParking().getId(), parking.getId())) {
            throw new BusinessRuleException("Cette réservation concerne un autre parking.");
        }
        if (entree.isBefore(reservation.getDebut().minus(AVANCE_RESERVATION)) || entree.isAfter(reservation.getFin())) {
            throw new BusinessRuleException("L'entrée est en dehors de la période réservée ("
                    + reservation.getDebut() + " → " + reservation.getFin() + ").");
        }
    }

    private void verifierPlaceLibre(PlaceParking place, ParkingVoiture parking, String immatriculation,
                                    LocalDateTime entree) {
        if (!Objects.equals(place.getParking().getId(), parking.getId())) {
            throw new BusinessRuleException("La place " + place.getNumero() + " n'est pas dans ce parking.");
        }
        if (!Boolean.TRUE.equals(place.getActive())) {
            throw new BusinessRuleException("La place " + place.getNumero() + " est hors service.");
        }
        boolean reserveeParUnAutre = reservationRepository
                .chevauchements(place.getId(), entree, entree.plusMinutes(1), -1L).stream()
                .anyMatch(r -> !r.getImmatriculation().equals(immatriculation));
        if (reserveeParUnAutre) {
            throw new BusinessRuleException("La place " + place.getNumero() + " est réservée en ce moment.");
        }
    }

    private SessionParking trouverSession(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Ticket de parking", id));
    }

    private String nouveauTicket() {
        String ticket;
        do {
            ticket = CodeGenerator.digits(8);
        } while (repository.existsByTicket(ticket));
        return ticket;
    }
}
