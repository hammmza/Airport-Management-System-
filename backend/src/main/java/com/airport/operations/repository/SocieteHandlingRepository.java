package com.airport.operations.repository;

import com.airport.operations.entity.SocieteHandling;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of SocieteHandling (Spring Data generates the SQL). */
public interface SocieteHandlingRepository extends JpaRepository<SocieteHandling, Long> {
}
