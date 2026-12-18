package com.airport.facturation.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/** An expense charged to a budget line. */
@Entity
@Table(name = "depense_operationnelle")
@Getter
@Setter
@NoArgsConstructor
public class DepenseOperationnelle {

    public enum Statut { ENGAGEE, PAYEE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ligne_budget_id", nullable = false)
    private LigneBudget ligneBudget;

    @Column(name = "date_depense", nullable = false)
    private LocalDate dateDepense;

    @Column(nullable = false, length = 200)
    private String libelle;

    @Column(nullable = false, precision = 14, scale = 3)
    private BigDecimal montant;

    @Column(length = 150)
    private String fournisseur;

    @Column(name = "reference_piece", length = 40)
    private String referencePiece;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Statut statut = Statut.ENGAGEE;
}
