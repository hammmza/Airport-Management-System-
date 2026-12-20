package com.airport.stocks.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** Quantity of an item in a warehouse. Only MouvementStockService changes it, never below zero. */
@Entity
@Table(name = "stock_entrepot")
@Getter
@Setter
@NoArgsConstructor
public class StockEntrepot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "article_id", nullable = false)
    private ArticleStock article;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entrepot_id", nullable = false)
    private Entrepot entrepot;

    @Column(nullable = false, precision = 14, scale = 3)
    private BigDecimal quantite = BigDecimal.ZERO;
}
