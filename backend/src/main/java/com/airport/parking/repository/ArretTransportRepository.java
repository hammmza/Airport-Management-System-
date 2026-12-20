package com.airport.parking.repository;

import com.airport.parking.entity.ArretTransport;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of ArretTransport (Spring Data generates the SQL). */
public interface ArretTransportRepository extends JpaRepository<ArretTransport, Long> {
}
