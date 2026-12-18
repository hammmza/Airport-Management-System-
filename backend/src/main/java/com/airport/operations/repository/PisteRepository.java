package com.airport.operations.repository;

import com.airport.operations.entity.Piste;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of Piste (Spring Data generates the SQL). */
public interface PisteRepository extends JpaRepository<Piste, Long> {
}
