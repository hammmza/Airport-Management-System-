package com.airport.maintenance.repository;

import com.airport.maintenance.entity.CategorieIncident;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategorieIncidentRepository extends JpaRepository<CategorieIncident, Long> {

    Optional<CategorieIncident> findByCode(String code);
}
