package com.airport.operations.repository;

import com.airport.operations.entity.ModeleAvion;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of ModeleAvion (Spring Data generates the SQL). */
public interface ModeleAvionRepository extends JpaRepository<ModeleAvion, Long> {
}
