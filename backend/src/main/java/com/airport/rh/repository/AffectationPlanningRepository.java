package com.airport.rh.repository;

import com.airport.rh.entity.AffectationPlanning;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AffectationPlanningRepository extends JpaRepository<AffectationPlanning, Long> {

    List<AffectationPlanning> findByEmployeIdAndDateJour(Long employeId, java.time.LocalDate dateJour);
}
