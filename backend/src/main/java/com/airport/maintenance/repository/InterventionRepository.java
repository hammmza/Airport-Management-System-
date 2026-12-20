package com.airport.maintenance.repository;

import com.airport.maintenance.entity.Intervention;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InterventionRepository extends JpaRepository<Intervention, Long> {

    List<Intervention> findByTechnicienId(Long technicienId);

    List<Intervention> findByOrdreId(Long ordreId);
}
