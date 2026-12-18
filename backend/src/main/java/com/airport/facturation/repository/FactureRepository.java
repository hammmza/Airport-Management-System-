package com.airport.facturation.repository;

import com.airport.facturation.entity.Facture;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of Facture (Spring Data generates the SQL). */
public interface FactureRepository extends JpaRepository<Facture, Long> {

    long countByNumeroStartingWith(String prefixe);
}
