package com.airport.parking.repository;

import com.airport.parking.entity.ConducteurTransport;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of ConducteurTransport (Spring Data generates the SQL). */
public interface ConducteurTransportRepository extends JpaRepository<ConducteurTransport, Long> {
}
