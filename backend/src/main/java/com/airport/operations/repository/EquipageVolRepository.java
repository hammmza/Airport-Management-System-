package com.airport.operations.repository;

import com.airport.operations.entity.EquipageVol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface EquipageVolRepository extends JpaRepository<EquipageVol, Long> {

    boolean existsByVolIdAndMembreId(Long volId, Long membreId);

    /** true if the crew member flies another (not cancelled) flight overlapping [debut, fin). */
    @Query("""
            select count(e) > 0 from EquipageVol e
            where e.membre.id = :membreId and e.vol.id <> :volId
              and e.vol.statut <> com.airport.operations.entity.StatutVol.ANNULE
              and e.vol.dateHeureDepart < :fin and :debut < e.vol.dateHeureArrivee""")
    boolean membreOccupe(@Param("membreId") Long membreId, @Param("volId") Long volId,
                         @Param("debut") LocalDateTime debut, @Param("fin") LocalDateTime fin);
}
