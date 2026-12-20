package com.airport.stocks.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** A delivery received for a purchase order (partial or complete). */
@Entity
@Table(name = "reception_achat")
@Getter
@Setter
@NoArgsConstructor
public class ReceptionAchat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String numero;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "commande_id", nullable = false)
    private CommandeAchat commande;

    @Column(name = "date_reception", nullable = false)
    private LocalDateTime dateReception;

    @Column(name = "bon_livraison", length = 40)
    private String bonLivraison;

    @Column(length = 300)
    private String commentaire;

    @Column(name = "recu_par", nullable = false, length = 150)
    private String recuPar;
}
