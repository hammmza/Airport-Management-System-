package com.airport.stocks.repository;

import com.airport.stocks.entity.MouvementStock;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of MouvementStock (Spring Data generates the SQL). */
public interface MouvementStockRepository extends JpaRepository<MouvementStock, Long> {
}
