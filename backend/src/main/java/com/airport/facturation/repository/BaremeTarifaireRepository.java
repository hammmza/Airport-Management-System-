package com.airport.facturation.repository;

import com.airport.facturation.entity.BaremeTarifaire;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of BaremeTarifaire (Spring Data generates the SQL). */
public interface BaremeTarifaireRepository extends JpaRepository<BaremeTarifaire, Long> {
}
