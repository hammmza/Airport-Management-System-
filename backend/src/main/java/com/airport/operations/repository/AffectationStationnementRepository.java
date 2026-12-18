package com.airport.operations.repository;

import com.airport.operations.entity.AffectationStationnement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface AffectationStationnementRepository extends JpaRepository<AffectationStationnement, Long> {

    /** true if the stand already holds another aircraft during [debut, fin). */
    @Query("""
            select count(a) > 0 from AffectationStationnement a
            where a.poste.id = :posteId and a.id <> :exclureId
              and a.debut < :fin and :debut < a.fin""")
    boolean posteOccupe(@Param("posteId") Long posteId, @Param("debut") LocalDateTime debut,
                        @Param("fin") LocalDateTime fin, @Param("exclureId") Long exclureId);

    /** true if the aircraft is already parked on another stand during [debut, fin). */
    @Query("""
            select count(a) > 0 from AffectationStationnement a
            where a.avion.id = :avionId and a.id <> :exclureId
              and a.debut < :fin and :debut < a.fin""")
    boolean avionDejaStationne(@Param("avionId") Long avionId, @Param("debut") LocalDateTime debut,
                               @Param("fin") LocalDateTime fin, @Param("exclureId") Long exclureId);
}
