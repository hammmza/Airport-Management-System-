package com.airport.maintenance.repository;

import com.airport.maintenance.entity.ExerciceUrgence;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExerciceUrgenceRepository extends JpaRepository<ExerciceUrgence, Long> {
}
