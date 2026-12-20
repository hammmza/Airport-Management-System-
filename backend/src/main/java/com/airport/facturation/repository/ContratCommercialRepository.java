package com.airport.facturation.repository;

import com.airport.facturation.entity.ContratCommercial;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of ContratCommercial (Spring Data generates the SQL). */
public interface ContratCommercialRepository extends JpaRepository<ContratCommercial, Long> {
}
