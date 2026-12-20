package com.airport.parking.repository;

import com.airport.parking.entity.ReservationLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface ReservationLocationRepository extends JpaRepository<ReservationLocation, Long> {

    boolean existsByReference(String reference);

    /** true if the car is already rented (not cancelled) on a period overlapping [debut, fin). */
    @Query("""
            select count(r) > 0 from ReservationLocation r
            where r.vehicule.id = :vehiculeId and r.id <> :exclureId
              and r.statut <> com.airport.parking.entity.ReservationLocation.Statut.ANNULEE
              and r.debut < :fin and :debut < r.fin""")
    boolean vehiculeReserve(@Param("vehiculeId") Long vehiculeId, @Param("debut") LocalDateTime debut,
                            @Param("fin") LocalDateTime fin, @Param("exclureId") Long exclureId);
}
