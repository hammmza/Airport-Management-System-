package com.airport.rh.repository;

import com.airport.rh.entity.EmployeCompetence;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmployeCompetenceRepository extends JpaRepository<EmployeCompetence, Long> {

    List<EmployeCompetence> findByEmployeId(Long employeId);

    Optional<EmployeCompetence> findFirstByEmployeIdAndCompetenceId(Long employeId, Long competenceId);
}
