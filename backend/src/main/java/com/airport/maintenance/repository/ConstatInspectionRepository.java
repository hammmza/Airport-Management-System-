package com.airport.maintenance.repository;

import com.airport.maintenance.entity.ConstatInspection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConstatInspectionRepository extends JpaRepository<ConstatInspection, Long> {

    List<ConstatInspection> findByInspectionId(Long inspectionId);
}
