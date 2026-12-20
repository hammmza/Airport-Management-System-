package com.airport.facturation.repository;

import com.airport.facturation.entity.LocalCommercial;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of LocalCommercial (Spring Data generates the SQL). */
public interface LocalCommercialRepository extends JpaRepository<LocalCommercial, Long> {
}
