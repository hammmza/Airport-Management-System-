package com.airport.operations.repository;

import com.airport.operations.entity.Avion;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of Avion (Spring Data generates the SQL). */
public interface AvionRepository extends JpaRepository<Avion, Long> {
}
