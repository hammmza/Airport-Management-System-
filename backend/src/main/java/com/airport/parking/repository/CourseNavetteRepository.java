package com.airport.parking.repository;

import com.airport.parking.entity.CourseNavette;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface CourseNavetteRepository extends JpaRepository<CourseNavette, Long> {

    /** true if the vehicle has another (not cancelled) trip overlapping [debut, fin). */
    @Query("""
            select count(c) > 0 from CourseNavette c
            where c.vehicule.id = :vehiculeId and c.id <> :exclureId
              and c.statut <> com.airport.parking.entity.CourseNavette.Statut.ANNULEE
              and c.departPrevu < :fin and :debut < c.arriveePrevue""")
    boolean vehiculeOccupe(@Param("vehiculeId") Long vehiculeId, @Param("debut") LocalDateTime debut,
                           @Param("fin") LocalDateTime fin, @Param("exclureId") Long exclureId);

    /** true if the driver has another (not cancelled) trip overlapping [debut, fin). */
    @Query("""
            select count(c) > 0 from CourseNavette c
            where c.conducteur.id = :conducteurId and c.id <> :exclureId
              and c.statut <> com.airport.parking.entity.CourseNavette.Statut.ANNULEE
              and c.departPrevu < :fin and :debut < c.arriveePrevue""")
    boolean conducteurOccupe(@Param("conducteurId") Long conducteurId, @Param("debut") LocalDateTime debut,
                             @Param("fin") LocalDateTime fin, @Param("exclureId") Long exclureId);
}
