package com.airport.stocks.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** Quantity received for one order line in a reception. */
@Entity
@Table(name = "ligne_reception_achat")
@Getter
@Setter
@NoArgsConstructor
public class LigneReceptionAchat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reception_id", nullable = false)
    private ReceptionAchat reception;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ligne_commande_id", nullable = false)
    private LigneCommandeAchat ligneCommande;

    @Column(name = "quantite_recue", nullable = false, precision = 14, scale = 3)
    private BigDecimal quantiteRecue;
}
