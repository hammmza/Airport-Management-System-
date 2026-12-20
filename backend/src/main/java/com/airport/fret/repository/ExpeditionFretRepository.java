package com.airport.fret.repository;

import com.airport.fret.entity.ExpeditionFret;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpeditionFretRepository extends JpaRepository<ExpeditionFret, Long> {

    boolean existsByNumeroLta(String numeroLta);
}
