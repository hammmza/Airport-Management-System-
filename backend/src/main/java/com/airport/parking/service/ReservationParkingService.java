package com.airport.parking.service;

import com.airport.common.crud.CrudService;
import com.airport.common.exception.BusinessRuleException;
import com.airport.common.util.CodeGenerator;
import com.airport.common.util.Periodes;
import com.airport.common.util.Textes;
import com.airport.parking.dto.ParkingDto.ReservationRequest;
import com.airport.parking.dto.ParkingDto.ReservationResponse;
import com.airport.parking.entity.PlaceParking;
import com.airport.parking.entity.ReservationParking;
import com.airport.parking.repository.PlaceParkingRepository;
import com.airport.parking.repository.ReservationParkingRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Space bookings. Rules:
 *  - the space and its car park are active;
 *  - the booking starts in the future and lasts at most 60 days;
 *  - NO OVERLAP: a space is never booked twice on overlapping periods (cancelled bookings ignored);
 *  - the estimated price comes from the car park's rate (FraisStationnement);
 *  - only a confirmed booking can be modified or cancelled.
 */
@Service
public class ReservationParkingService
        extends CrudService<ReservationParking, ReservationRequest, ReservationResponse> {

    static final Duration DUREE_MAXIMUM = Duration.ofDays(60);

    private final ReservationParkingRepository repository;
    private final PlaceParkingRepository placeRepository;
    private final TarifService tarifService;
    private final Clock clock;

    public ReservationParkingService(ReservationParkingRepository repository, PlaceParkingRepository placeRepository,
                                     TarifService tarifService, Clock clock) {
        this.repository = repository;
        this.placeRepository = placeRepository;
        this.tarifService = tarifService;
        this.clock = clock;
    }

    @Override protected JpaRepository<ReservationParking, Long> repository() { return repository; }
    @Override protected String resourceName() { return "Réservation de parking"; }
    @Override protected ReservationParking newEntity() { return new ReservationParking(); }
    @Override protected Sort sort() { return Sort.by(Sort.Direction.DESC, "debut"); }

    @Override
    protected List<ReservationParking> search(Map<String, String> filters) {
        String statut = filter(filters, "statut");
        return repository.findAll(sort()).stream()
                .filter(r -> statut == null || r.getStatut().name().equals(statut))
                .toList();
    }

    @Override
    protected void apply(ReservationRequest request, ReservationParking reservation) {
        if (reservation.getId() != null && reservation.getStatut() != ReservationParking.Statut.CONFIRMEE) {
            throw new BusinessRuleException("Seule une réservation confirmée peut être modifiée.");
        }
        Periodes.verifierOrdre(request.debut(), request.fin(), "Réservation");
        LocalDateTime maintenant = LocalDateTime.now(clock);
        if (reservation.getId() == null && request.debut().isBefore(maintenant.minusMinutes(5))) {
            throw new BusinessRuleException("Une réservation ne peut pas commencer dans le passé.");
        }
        if (Duration.between(request.debut(), request.fin()).compareTo(DUREE_MAXIMUM) > 0) {
            throw new BusinessRuleException("Une réservation dure au maximum 60 jours.");
        }
        PlaceParking place = trouver(placeRepository, request.placeId(), "Place");
        if (!Boolean.TRUE.equals(place.getActive()) || !Boolean.TRUE.equals(place.getParking().getActif())) {
            throw new BusinessRuleException("La place " + place.getNumero() + " n'est pas disponible à la réservation.");
        }
        List<ReservationParking> conflits =
                repository.chevauchements(place.getId(), request.debut(), request.fin(), exclure(reservation.getId()));
        if (!conflits.isEmpty()) {
            ReservationParking autre = conflits.get(0);
            throw new BusinessRuleException("La place " + place.getNumero() + " est déjà réservée du "
                    + autre.getDebut() + " au " + autre.getFin() + ".");
        }

        reservation.setPlace(place);
        reservation.setClientNom(request.clientNom().trim());
        reservation.setClientEmail(request.clientEmail().trim().toLowerCase());
        reservation.setImmatriculation(Textes.majuscules(request.immatriculation()));
        reservation.setDebut(request.debut());
        reservation.setFin(request.fin());
        reservation.setMontantEstime(tarifService.tarifDu(place.getParking().getId(), request.debut().toLocalDate())
                .map(t -> FraisStationnement.calculer(t, request.debut(), request.fin()))
                .orElse(BigDecimal.ZERO));
        if (reservation.getId() == null) {
            reservation.setReference(nouvelleReference());
            reservation.setDateCreation(maintenant);
        }
    }

    /** POST /api/parking/reservations/{id}/annulation */
    @Transactional
    public ReservationResponse annuler(Long id) {
        ReservationParking reservation = findEntity(id);
        if (reservation.getStatut() != ReservationParking.Statut.CONFIRMEE) {
            throw new BusinessRuleException("Seule une réservation confirmée peut être annulée.");
        }
        reservation.setStatut(ReservationParking.Statut.ANNULEE);
        return toResponse(reservation);
    }

    private String nouvelleReference() {
        String reference;
        do {
            reference = "P" + CodeGenerator.alphanumeric(7);
        } while (repository.existsByReference(reference));
        return reference;
    }

    @Override
    protected ReservationResponse toResponse(ReservationParking entity) {
        return ReservationResponse.from(entity);
    }
}
