package com.airport.maintenance.repository;

import com.airport.maintenance.entity.PieceIntervention;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PieceInterventionRepository extends JpaRepository<PieceIntervention, Long> {

    List<PieceIntervention> findByInterventionId(Long interventionId);
}
