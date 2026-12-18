package com.airport.parking.repository;

import com.airport.parking.entity.ReservationNavette;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservationNavetteRepository extends JpaRepository<ReservationNavette, Long> {

    /** Seats already booked on a trip (confirmed bookings, the edited one excluded). */
    @Query("""
            select coalesce(sum(r.nombrePlaces), 0) from ReservationNavette r
            where r.course.id = :courseId and r.id <> :exclureId
              and r.statut = com.airport.parking.entity.ReservationNavette.Statut.CONFIRMEE""")
    long placesReservees(@Param("courseId") Long courseId, @Param("exclureId") Long exclureId);
}
