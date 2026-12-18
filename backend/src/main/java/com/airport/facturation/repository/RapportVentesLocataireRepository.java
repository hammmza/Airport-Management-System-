package com.airport.facturation.repository;

import com.airport.facturation.entity.RapportVentesLocataire;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of RapportVentesLocataire (Spring Data generates the SQL). */
public interface RapportVentesLocataireRepository extends JpaRepository<RapportVentesLocataire, Long> {

    boolean existsByBailIdAndPeriode(Long bailId, java.time.LocalDate periode);
}
