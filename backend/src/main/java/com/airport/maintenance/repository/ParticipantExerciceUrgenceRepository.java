package com.airport.maintenance.repository;

import com.airport.maintenance.entity.ParticipantExerciceUrgence;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ParticipantExerciceUrgenceRepository extends JpaRepository<ParticipantExerciceUrgence, Long> {

    List<ParticipantExerciceUrgence> findByExerciceId(Long exerciceId);

    boolean existsByExerciceIdAndEmployeId(Long exerciceId, Long employeId);
}
