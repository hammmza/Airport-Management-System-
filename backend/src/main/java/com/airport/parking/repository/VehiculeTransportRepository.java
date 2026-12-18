package com.airport.parking.repository;

import com.airport.parking.entity.VehiculeTransport;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of VehiculeTransport (Spring Data generates the SQL). */
public interface VehiculeTransportRepository extends JpaRepository<VehiculeTransport, Long> {
}
