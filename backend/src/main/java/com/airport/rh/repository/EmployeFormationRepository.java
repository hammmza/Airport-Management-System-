package com.airport.rh.repository;

import com.airport.rh.entity.EmployeFormation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeFormationRepository extends JpaRepository<EmployeFormation, Long> {

    long countByFormationId(Long formationId);

    boolean existsByFormationIdAndEmployeId(Long formationId, Long employeId);
}
