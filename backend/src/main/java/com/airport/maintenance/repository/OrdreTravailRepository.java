package com.airport.maintenance.repository;

import com.airport.maintenance.entity.OrdreTravail;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrdreTravailRepository extends JpaRepository<OrdreTravail, Long> {

    long countByNumeroStartingWith(String prefixe);

    List<OrdreTravail> findByIncidentId(Long incidentId);

    List<OrdreTravail> findByEquipementId(Long equipementId);

    List<OrdreTravail> findByPlanId(Long planId);
}
