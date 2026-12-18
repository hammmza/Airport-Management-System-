package com.airport.parking.repository;

import com.airport.parking.entity.ReservationParking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReservationParkingRepository extends JpaRepository<ReservationParking, Long> {

    boolean existsByReference(String reference);

    Optional<ReservationParking> findByReference(String reference);

    /** Confirmed bookings of the space overlapping [debut, fin) (the edited one excluded). */
    @Query("""
            select r from ReservationParking r
            where r.place.id = :placeId and r.id <> :exclureId
              and r.statut = com.airport.parking.entity.ReservationParking.Statut.CONFIRMEE
              and r.debut < :fin and :debut < r.fin""")
    List<ReservationParking> chevauchements(@Param("placeId") Long placeId, @Param("debut") LocalDateTime debut,
                                            @Param("fin") LocalDateTime fin, @Param("exclureId") Long exclureId);
}
