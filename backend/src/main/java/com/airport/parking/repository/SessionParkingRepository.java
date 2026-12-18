package com.airport.parking.repository;

import com.airport.parking.entity.SessionParking;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SessionParkingRepository extends JpaRepository<SessionParking, Long> {

    boolean existsByTicket(String ticket);

    /** Is this vehicle already inside a car park? */
    boolean existsByImmatriculationAndStatut(String immatriculation, SessionParking.Statut statut);

    /** Is this space already taken by a vehicle inside? */
    boolean existsByPlaceIdAndStatut(Long placeId, SessionParking.Statut statut);

    /** Vehicles currently inside a car park (compared with its capacity). */
    long countByParkingIdAndStatut(Long parkingId, SessionParking.Statut statut);
}
