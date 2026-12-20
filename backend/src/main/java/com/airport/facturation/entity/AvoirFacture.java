package com.airport.facturation.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/** A credit note: the only way to correct a validated invoice. */
@Entity
@Table(name = "avoir_facture")
@Getter
@Setter
@NoArgsConstructor
public class AvoirFacture {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String numero;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "facture_id", nullable = false)
    private Facture facture;

    @Column(name = "date_avoir", nullable = false)
    private LocalDate dateAvoir;

    @Column(nullable = false, length = 300)
    private String motif;

    @Column(name = "montant_ht", nullable = false, precision = 14, scale = 3)
    private BigDecimal montantHt;

    @Column(name = "taux_tva", nullable = false, precision = 5, scale = 2)
    private BigDecimal tauxTva;

    @Column(name = "montant_tva", nullable = false, precision = 14, scale = 3)
    private BigDecimal montantTva;

    @Column(name = "montant_ttc", nullable = false, precision = 14, scale = 3)
    private BigDecimal montantTtc;
}
