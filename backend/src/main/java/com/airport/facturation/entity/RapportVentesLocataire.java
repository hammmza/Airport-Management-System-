package com.airport.facturation.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Monthly turnover declared by a tenant; the variable rent is turnover x lease percentage. */
@Entity
@Table(name = "rapport_ventes_locataire")
@Getter
@Setter
@NoArgsConstructor
public class RapportVentesLocataire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bail_id", nullable = false)
    private BailCommercial bail;

    /** First day of the declared month. */
    @Column(nullable = false)
    private LocalDate periode;

    @Column(name = "chiffre_affaires", nullable = false, precision = 14, scale = 3)
    private BigDecimal chiffreAffaires;

    @Column(name = "redevance_calculee", nullable = false, precision = 14, scale = 3)
    private BigDecimal redevanceCalculee;

    @Column(name = "date_declaration", nullable = false)
    private LocalDate dateDeclaration;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "facture_id")
    private Facture facture;
}
