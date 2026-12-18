package com.airport.operations.repository;

import com.airport.operations.entity.Vol;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

/** Flights. The first method is used by the passenger module (must not change). */
public interface VolRepository extends JpaRepository<Vol, Long> {

    /**
     * Flights departing after the given date, earliest first.
     * The method name is translated by Spring Data into:
     *   WHERE date_heure_depart >= ? ORDER BY date_heure_depart ASC
     * @EntityGraph loads the airline in the same query (avoids the "N+1 queries" problem).
     */
    @EntityGraph(attributePaths = "compagnie")
    List<Vol> findByDateHeureDepartGreaterThanEqualOrderByDateHeureDepartAsc(LocalDateTime from);

    /** Every flight with its airline and aircraft, for the operations lists. */
    @EntityGraph(attributePaths = {"compagnie", "avion"})
    @Query("select v from Vol v order by v.dateHeureDepart")
    List<Vol> findAllWithDetails();

    /**
     * Other (not cancelled) flights of the same aircraft that are incompatible with [debut, fin):
     * the caller widens the period by the minimum turnaround time.
     */
    @Query("""
            select v from Vol v
            where v.avion.id = :avionId and v.id <> :exclureId
              and v.statut <> com.airport.operations.entity.StatutVol.ANNULE
              and v.dateHeureDepart < :fin and :debut < v.dateHeureArrivee""")
    List<Vol> volsIncompatibles(@Param("avionId") Long avionId, @Param("debut") LocalDateTime debut,
                                @Param("fin") LocalDateTime fin, @Param("exclureId") Long exclureId);

    /** Reservations of the passenger module on this flight (read-only link between modules). */
    @Query(value = "select count(*) from reservation where vol_id = :volId", nativeQuery = true)
    long countReservations(@Param("volId") Long volId);

    /** Seats already generated for this flight by the passenger module. */
    @Query(value = "select count(*) from siege_avion where vol_id = :volId", nativeQuery = true)
    long countSieges(@Param("volId") Long volId);
}
