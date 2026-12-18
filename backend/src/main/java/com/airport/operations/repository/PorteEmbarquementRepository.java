package com.airport.operations.repository;

import com.airport.operations.entity.PorteEmbarquement;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of PorteEmbarquement (Spring Data generates the SQL). */
public interface PorteEmbarquementRepository extends JpaRepository<PorteEmbarquement, Long> {
}
