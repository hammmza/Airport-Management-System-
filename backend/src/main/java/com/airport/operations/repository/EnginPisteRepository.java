package com.airport.operations.repository;

import com.airport.operations.entity.EnginPiste;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of EnginPiste (Spring Data generates the SQL). */
public interface EnginPisteRepository extends JpaRepository<EnginPiste, Long> {
}
