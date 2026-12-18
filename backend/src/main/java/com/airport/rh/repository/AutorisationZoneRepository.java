package com.airport.rh.repository;

import com.airport.rh.entity.AutorisationZone;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AutorisationZoneRepository extends JpaRepository<AutorisationZone, Long> {

    Optional<AutorisationZone> findByBadgeIdAndZoneId(Long badgeId, Long zoneId);
}
