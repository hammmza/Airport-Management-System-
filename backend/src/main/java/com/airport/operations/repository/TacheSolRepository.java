package com.airport.operations.repository;

import com.airport.operations.entity.TacheSol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface TacheSolRepository extends JpaRepository<TacheSol, Long> {

    /** true if the vehicle already has another (not cancelled) task overlapping [debut, fin). */
    @Query("""
            select count(t) > 0 from TacheSol t
            where t.engin.id = :enginId and t.id <> :exclureId
              and t.statut <> com.airport.operations.entity.TacheSol.Statut.ANNULEE
              and t.debutPrevu < :fin and :debut < t.finPrevue""")
    boolean enginOccupe(@Param("enginId") Long enginId, @Param("debut") LocalDateTime debut,
                        @Param("fin") LocalDateTime fin, @Param("exclureId") Long exclureId);
}
