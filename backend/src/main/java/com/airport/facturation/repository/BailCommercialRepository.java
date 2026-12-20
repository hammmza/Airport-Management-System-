package com.airport.facturation.repository;

import com.airport.facturation.entity.BailCommercial;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Access to the table of BailCommercial (Spring Data generates the SQL). */
public interface BailCommercialRepository extends JpaRepository<BailCommercial, Long> {

    List<BailCommercial> findByLocalId(Long localId);
}
