package com.airport.parking.repository;

import com.airport.parking.entity.LigneNavette;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of LigneNavette (Spring Data generates the SQL). */
public interface LigneNavetteRepository extends JpaRepository<LigneNavette, Long> {
}
