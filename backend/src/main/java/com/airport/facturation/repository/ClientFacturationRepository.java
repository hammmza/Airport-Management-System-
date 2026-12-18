package com.airport.facturation.repository;

import com.airport.facturation.entity.ClientFacturation;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of ClientFacturation (Spring Data generates the SQL). */
public interface ClientFacturationRepository extends JpaRepository<ClientFacturation, Long> {
}
