package com.airport.facturation.entity;

import com.airport.rh.entity.Departement;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** The yearly budget of a department (one per department and year). */
@Entity
@Table(name = "budget_departement")
@Getter
@Setter
@NoArgsConstructor
public class BudgetDepartement {

    public enum Statut { PREVISIONNEL, VALIDE, CLOTURE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "departement_id", nullable = false)
    private Departement departement;

    @Column(nullable = false)
    private Integer annee;

    @Column(name = "montant_alloue", nullable = false, precision = 14, scale = 3)
    private BigDecimal montantAlloue;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Statut statut = Statut.PREVISIONNEL;
}
