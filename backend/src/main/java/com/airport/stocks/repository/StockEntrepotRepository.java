package com.airport.stocks.repository;

import com.airport.stocks.entity.StockEntrepot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/** Access to the table of StockEntrepot (Spring Data generates the SQL). */
public interface StockEntrepotRepository extends JpaRepository<StockEntrepot, Long> {

    Optional<StockEntrepot> findByArticleIdAndEntrepotId(Long articleId, Long entrepotId);

    List<StockEntrepot> findByArticleId(Long articleId);
}
