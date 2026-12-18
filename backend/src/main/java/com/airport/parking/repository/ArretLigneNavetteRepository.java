package com.airport.parking.repository;

import com.airport.parking.entity.ArretLigneNavette;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of ArretLigneNavette (Spring Data generates the SQL). */
public interface ArretLigneNavetteRepository extends JpaRepository<ArretLigneNavette, Long> {
}
