package com.airport.stocks.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** A stocked item. Alert when its total quantity is at or below seuilAlerte. */
@Entity
@Table(name = "article_stock")
@Getter
@Setter
@NoArgsConstructor
public class ArticleStock {

    public enum Categorie { PIECE_DETACHEE, CONSOMMABLE, CARBURANT, FOURNITURE, EQUIPEMENT_SECURITE }

    public enum Unite { UNITE, LITRE, KG, CARTON, METRE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String reference;

    @Column(nullable = false, length = 150)
    private String designation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Categorie categorie;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Unite unite;

    @Column(name = "seuil_alerte", nullable = false, precision = 14, scale = 3)
    private BigDecimal seuilAlerte = BigDecimal.ZERO;

    /** Weighted average purchase price, updated at each reception. */
    @Column(name = "prix_unitaire_moyen", nullable = false, precision = 12, scale = 3)
    private BigDecimal prixUnitaireMoyen = BigDecimal.ZERO;

    @Column(nullable = false)
    private Boolean actif = true;
}
