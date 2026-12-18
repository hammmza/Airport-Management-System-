package com.airport.facturation.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/** A payment received for an invoice. Its reference is unique: the same payment cannot be entered twice. */
@Entity
@Table(name = "reglement_facture")
@Getter
@Setter
@NoArgsConstructor
public class ReglementFacture {

    public enum Mode { VIREMENT, CHEQUE, ESPECES, CARTE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "facture_id", nullable = false)
    private Facture facture;

    @Column(nullable = false, unique = true, length = 40)
    private String reference;

    @Column(name = "date_reglement", nullable = false)
    private LocalDate dateReglement;

    @Column(nullable = false, precision = 14, scale = 3)
    private BigDecimal montant;

    @Enumerated(EnumType.STRING)
    @Column(name = "mode_reglement", nullable = false, length = 20)
    private Mode modeReglement;
}
