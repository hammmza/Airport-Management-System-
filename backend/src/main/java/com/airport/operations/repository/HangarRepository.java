package com.airport.operations.repository;

import com.airport.operations.entity.Hangar;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of Hangar (Spring Data generates the SQL). */
public interface HangarRepository extends JpaRepository<Hangar, Long> {
}
