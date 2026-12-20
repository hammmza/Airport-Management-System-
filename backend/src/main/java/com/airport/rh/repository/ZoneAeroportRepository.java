package com.airport.rh.repository;

import com.airport.rh.entity.ZoneAeroport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ZoneAeroportRepository extends JpaRepository<ZoneAeroport, Long> {

    Optional<ZoneAeroport> findByCode(String code);
}
