package com.airport.parking.repository;

import com.airport.parking.entity.ClientLocation;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of ClientLocation (Spring Data generates the SQL). */
public interface ClientLocationRepository extends JpaRepository<ClientLocation, Long> {
}
