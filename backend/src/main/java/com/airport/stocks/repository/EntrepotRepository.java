package com.airport.stocks.repository;

import com.airport.stocks.entity.Entrepot;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of Entrepot (Spring Data generates the SQL). */
public interface EntrepotRepository extends JpaRepository<Entrepot, Long> {
}
