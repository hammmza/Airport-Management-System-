package com.airport.facturation.repository;

import com.airport.facturation.entity.AvoirFacture;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Access to the table of AvoirFacture (Spring Data generates the SQL). */
public interface AvoirFactureRepository extends JpaRepository<AvoirFacture, Long> {

    List<AvoirFacture> findByFactureId(Long factureId);

    long countByNumeroStartingWith(String prefixe);
}
