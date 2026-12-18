package com.airport.stocks.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** One item of a purchase order; quantiteRecue = sum of its reception lines. */
@Entity
@Table(name = "ligne_commande_achat")
@Getter
@Setter
@NoArgsConstructor
public class LigneCommandeAchat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "commande_id", nullable = false)
    private CommandeAchat commande;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "article_id", nullable = false)
    private ArticleStock article;

    @Column(name = "quantite_commandee", nullable = false, precision = 14, scale = 3)
    private BigDecimal quantiteCommandee;

    @Column(name = "prix_unitaire", nullable = false, precision = 12, scale = 3)
    private BigDecimal prixUnitaire;

    @Column(name = "quantite_recue", nullable = false, precision = 14, scale = 3)
    private BigDecimal quantiteRecue = BigDecimal.ZERO;

    public BigDecimal resteARecevoir() {
        return quantiteCommandee.subtract(quantiteRecue);
    }
}
