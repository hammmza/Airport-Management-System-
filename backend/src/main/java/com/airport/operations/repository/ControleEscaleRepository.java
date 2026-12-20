package com.airport.operations.repository;

import com.airport.operations.entity.ControleEscale;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of ControleEscale (Spring Data generates the SQL). */
public interface ControleEscaleRepository extends JpaRepository<ControleEscale, Long> {
}
