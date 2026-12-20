package com.airport.stocks.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A purchase order. Creating or sending it does NOT change the stock: only receptions do.
 * BROUILLON -> ENVOYEE -> PARTIELLEMENT_RECUE -> RECUE, or ANNULEE before any reception.
 */
@Entity
@Table(name = "commande_achat")
@Getter
@Setter
@NoArgsConstructor
public class CommandeAchat {

    public enum Statut { BROUILLON, ENVOYEE, PARTIELLEMENT_RECUE, RECUE, ANNULEE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String numero;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fournisseur_id", nullable = false)
    private Fournisseur fournisseur;

    /** Delivery warehouse: the received quantities go into its stock. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entrepot_id", nullable = false)
    private Entrepot entrepot;

    @Column(name = "date_commande", nullable = false)
    private LocalDate dateCommande;

    @Column(name = "date_livraison_prevue")
    private LocalDate dateLivraisonPrevue;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private Statut statut = Statut.BROUILLON;

    @Column(name = "total_ht", nullable = false, precision = 14, scale = 3)
    private BigDecimal totalHt = BigDecimal.ZERO;

    @Column(length = 300)
    private String commentaire;
}
