package com.airport.operations.repository;

import com.airport.operations.entity.EscaleAvion;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of EscaleAvion (Spring Data generates the SQL). */
public interface EscaleAvionRepository extends JpaRepository<EscaleAvion, Long> {
}
