package com.airport.operations.repository;

import com.airport.operations.entity.AffectationComptoirVol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AffectationComptoirVolRepository extends JpaRepository<AffectationComptoirVol, Long> {

    /** true if the counter already has another assignment overlapping [debut, fin). */
    @Query("""
            select count(a) > 0 from AffectationComptoirVol a
            where a.comptoir.id = :ressourceId and a.id <> :exclureId
              and a.debut < :fin and :debut < a.fin""")
    boolean chevauchement(@Param("ressourceId") Long ressourceId, @Param("debut") LocalDateTime debut,
                          @Param("fin") LocalDateTime fin, @Param("exclureId") Long exclureId);

    @Query("select a from AffectationComptoirVol a join fetch a.vol join fetch a.comptoir order by a.debut desc")
    List<AffectationComptoirVol> findAllWithDetails();
}
