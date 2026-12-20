package com.airport.facturation.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** One line of an invoice. Its amounts are computed from quantity x unit price and the VAT rate. */
@Entity
@Table(name = "ligne_facture")
@Getter
@Setter
@NoArgsConstructor
public class LigneFacture {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "facture_id", nullable = false)
    private Facture facture;

    @Column(nullable = false, length = 200)
    private String designation;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal quantite;

    @Column(name = "prix_unitaire", nullable = false, precision = 12, scale = 3)
    private BigDecimal prixUnitaire;

    @Column(name = "taux_tva", nullable = false, precision = 5, scale = 2)
    private BigDecimal tauxTva;

    @Column(name = "montant_ht", nullable = false, precision = 14, scale = 3)
    private BigDecimal montantHt;

    @Column(name = "montant_tva", nullable = false, precision = 14, scale = 3)
    private BigDecimal montantTva;

    @Column(name = "montant_ttc", nullable = false, precision = 14, scale = 3)
    private BigDecimal montantTtc;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bareme_id")
    private BaremeTarifaire bareme;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "prestation_id")
    private PrestationFacturable prestation;
}
