package com.airport.parking.repository;

import com.airport.parking.entity.PrestataireTransport;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of PrestataireTransport (Spring Data generates the SQL). */
public interface PrestataireTransportRepository extends JpaRepository<PrestataireTransport, Long> {
}
