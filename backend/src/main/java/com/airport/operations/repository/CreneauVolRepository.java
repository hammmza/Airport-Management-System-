package com.airport.operations.repository;

import com.airport.operations.entity.CreneauVol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface CreneauVolRepository extends JpaRepository<CreneauVol, Long> {

    /** true if the runway already has another slot overlapping [debut, fin). */
    @Query("""
            select count(c) > 0 from CreneauVol c
            where c.piste.id = :pisteId and c.id <> :exclureId
              and c.debut < :fin and :debut < c.fin""")
    boolean chevauchement(@Param("pisteId") Long pisteId, @Param("debut") LocalDateTime debut,
                          @Param("fin") LocalDateTime fin, @Param("exclureId") Long exclureId);
}
