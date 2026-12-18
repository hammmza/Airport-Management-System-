package com.airport.operations.repository;

import com.airport.operations.entity.AffectationCarrouselVol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AffectationCarrouselVolRepository extends JpaRepository<AffectationCarrouselVol, Long> {

    /** true if the carousel already has another assignment overlapping [debut, fin). */
    @Query("""
            select count(a) > 0 from AffectationCarrouselVol a
            where a.carrousel.id = :ressourceId and a.id <> :exclureId
              and a.debut < :fin and :debut < a.fin""")
    boolean chevauchement(@Param("ressourceId") Long ressourceId, @Param("debut") LocalDateTime debut,
                          @Param("fin") LocalDateTime fin, @Param("exclureId") Long exclureId);

    @Query("select a from AffectationCarrouselVol a join fetch a.vol join fetch a.carrousel order by a.debut desc")
    List<AffectationCarrouselVol> findAllWithDetails();
}
