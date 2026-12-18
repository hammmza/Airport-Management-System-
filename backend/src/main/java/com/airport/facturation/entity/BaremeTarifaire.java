package com.airport.facturation.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** An entry of the price list: landing fee per tonne, passenger fee, rent per m2... */
@Entity
@Table(name = "bareme_tarifaire")
@Getter
@Setter
@NoArgsConstructor
public class BaremeTarifaire {

    public enum Categorie {
        REDEVANCE_ATTERRISSAGE, REDEVANCE_STATIONNEMENT, REDEVANCE_PASSAGER, LOYER, SERVICE, AUTRE
    }

    public enum Unite { FORFAIT, TONNE, PASSAGER, HEURE, M2_MOIS, JOUR }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Column(nullable = false, length = 150)
    private String libelle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Categorie categorie;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Unite unite;

    @Column(name = "prix_unitaire", nullable = false, precision = 12, scale = 3)
    private BigDecimal prixUnitaire;

    @Column(name = "taux_tva", nullable = false, precision = 5, scale = 2)
    private BigDecimal tauxTva;

    @Column(nullable = false)
    private Boolean actif = true;
}
