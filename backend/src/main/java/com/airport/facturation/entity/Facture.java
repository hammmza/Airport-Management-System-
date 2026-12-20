package com.airport.facturation.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * An invoice. Its totals are computed from its lines (FactureService.recalculer), never typed.
 * Life: BROUILLON (lines editable) -> VALIDEE (number given, frozen) -> PAYEE_PARTIELLEMENT -> PAYEE;
 * ANNULEE when credit notes cancel the whole amount.
 */
@Entity
@Table(name = "facture")
@Getter
@Setter
@NoArgsConstructor
public class Facture {

    public enum Statut { BROUILLON, VALIDEE, PAYEE_PARTIELLEMENT, PAYEE, ANNULEE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** FA-2026-00001, given at validation (a draft has no number). */
    @Column(unique = true, length = 20)
    private String numero;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private ClientFacturation client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contrat_id")
    private ContratCommercial contrat;

    @Column(name = "date_emission", nullable = false)
    private LocalDate dateEmission;

    @Column(name = "date_echeance", nullable = false)
    private LocalDate dateEcheance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private Statut statut = Statut.BROUILLON;

    @Column(name = "total_ht", nullable = false, precision = 14, scale = 3)
    private BigDecimal totalHt = BigDecimal.ZERO;

    @Column(name = "total_tva", nullable = false, precision = 14, scale = 3)
    private BigDecimal totalTva = BigDecimal.ZERO;

    @Column(name = "total_ttc", nullable = false, precision = 14, scale = 3)
    private BigDecimal totalTtc = BigDecimal.ZERO;

    @Column(name = "total_avoirs", nullable = false, precision = 14, scale = 3)
    private BigDecimal totalAvoirs = BigDecimal.ZERO;

    @Column(name = "montant_regle", nullable = false, precision = 14, scale = 3)
    private BigDecimal montantRegle = BigDecimal.ZERO;

    @Column(length = 300)
    private String commentaire;

    @Column(name = "date_validation")
    private LocalDateTime dateValidation;

    /** What the customer still owes: total - credit notes - payments. */
    public BigDecimal resteDu() {
        return totalTtc.subtract(totalAvoirs).subtract(montantRegle);
    }

    public boolean estBrouillon() {
        return statut == Statut.BROUILLON;
    }
}
