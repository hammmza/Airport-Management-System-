package com.airport.operations.repository;

import com.airport.operations.entity.AffectationPorteVol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AffectationPorteVolRepository extends JpaRepository<AffectationPorteVol, Long> {

    /**
     * true if the gate already has another assignment overlapping [debut, fin).
     * Two periods overlap when each starts before the other ends.
     * exclureId = the assignment being edited (-1 when creating).
     */
    @Query("""
            select count(a) > 0 from AffectationPorteVol a
            where a.porte.id = :ressourceId and a.id <> :exclureId
              and a.debut < :fin and :debut < a.fin""")
    boolean chevauchement(@Param("ressourceId") Long ressourceId, @Param("debut") LocalDateTime debut,
                          @Param("fin") LocalDateTime fin, @Param("exclureId") Long exclureId);

    /** The latest gate of a flight (shown in the flight lists). */
    Optional<AffectationPorteVol> findFirstByVolIdOrderByDebutDesc(Long volId);

    @Query("select a from AffectationPorteVol a join fetch a.vol join fetch a.porte order by a.debut desc")
    List<AffectationPorteVol> findAllWithDetails();
}
