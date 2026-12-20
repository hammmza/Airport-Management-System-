package com.airport.maintenance.repository;

import com.airport.maintenance.entity.ActionCorrective;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ActionCorrectiveRepository extends JpaRepository<ActionCorrective, Long> {

    List<ActionCorrective> findByConstatInspectionId(Long inspectionId);

    List<ActionCorrective> findByConstatId(Long constatId);

    List<ActionCorrective> findByIncidentId(Long incidentId);
}
