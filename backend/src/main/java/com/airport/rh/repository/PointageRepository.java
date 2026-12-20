package com.airport.rh.repository;

import com.airport.rh.entity.Pointage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PointageRepository extends JpaRepository<Pointage, Long> {

    Optional<Pointage> findFirstByEmployeIdAndHeureSortieIsNull(Long employeId);
}
