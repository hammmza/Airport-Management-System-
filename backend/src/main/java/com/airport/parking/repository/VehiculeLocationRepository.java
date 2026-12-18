package com.airport.parking.repository;

import com.airport.parking.entity.VehiculeLocation;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of VehiculeLocation (Spring Data generates the SQL). */
public interface VehiculeLocationRepository extends JpaRepository<VehiculeLocation, Long> {
}
