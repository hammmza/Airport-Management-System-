package com.airport.stocks.repository;

import com.airport.stocks.entity.ArticleStock;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of ArticleStock (Spring Data generates the SQL). */
public interface ArticleStockRepository extends JpaRepository<ArticleStock, Long> {
}
