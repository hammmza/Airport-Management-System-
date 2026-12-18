package com.airport.facturation.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** A line of a department budget (staff, operations, investment...). */
@Entity
@Table(name = "ligne_budget")
@Getter
@Setter
@NoArgsConstructor
public class LigneBudget {

    public enum Categorie { PERSONNEL, FONCTIONNEMENT, INVESTISSEMENT, MAINTENANCE, AUTRE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "budget_id", nullable = false)
    private BudgetDepartement budget;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Categorie categorie;

    @Column(nullable = false, length = 150)
    private String libelle;

    @Column(name = "montant_prevu", nullable = false, precision = 14, scale = 3)
    private BigDecimal montantPrevu;
}
