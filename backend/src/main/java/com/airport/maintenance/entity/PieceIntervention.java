package com.airport.maintenance.entity;

import com.airport.stocks.entity.ArticleStock;
import com.airport.stocks.entity.Entrepot;
import com.airport.stocks.entity.MouvementStock;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** A spare part used in an intervention: it leaves the stock through a SORTIE movement. */
@Entity
@Table(name = "piece_intervention")
@Getter
@Setter
@NoArgsConstructor
public class PieceIntervention {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "intervention_id", nullable = false)
    private Intervention intervention;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "article_id", nullable = false)
    private ArticleStock article;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entrepot_id", nullable = false)
    private Entrepot entrepot;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal quantite;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mouvement_id")
    private MouvementStock mouvement;
}
