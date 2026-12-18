package com.airport.operations.repository;

import com.airport.operations.entity.AffectationHangar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface AffectationHangarRepository extends JpaRepository<AffectationHangar, Long> {

    /** Number of other aircraft in the hangar during [debut, fin) (compared with its capacity). */
    @Query("""
            select count(a) from AffectationHangar a
            where a.hangar.id = :hangarId and a.id <> :exclureId
              and a.debut < :fin and :debut < a.fin""")
    long occupation(@Param("hangarId") Long hangarId, @Param("debut") LocalDateTime debut,
                    @Param("fin") LocalDateTime fin, @Param("exclureId") Long exclureId);

    /** true if the aircraft is already in a hangar during [debut, fin). */
    @Query("""
            select count(a) > 0 from AffectationHangar a
            where a.avion.id = :avionId and a.id <> :exclureId
              and a.debut < :fin and :debut < a.fin""")
    boolean avionDejaEnHangar(@Param("avionId") Long avionId, @Param("debut") LocalDateTime debut,
                              @Param("fin") LocalDateTime fin, @Param("exclureId") Long exclureId);
}
