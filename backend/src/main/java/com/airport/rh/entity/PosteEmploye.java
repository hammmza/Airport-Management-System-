package com.airport.rh.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** A job position of a department, with its salary range. */
@Entity
@Table(name = "poste_employe")
@Getter
@Setter
@NoArgsConstructor
public class PosteEmploye {

    public enum Niveau { EXECUTION, MAITRISE, CADRE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 15)
    private String code;

    @Column(nullable = false, length = 120)
    private String intitule;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "departement_id", nullable = false)
    private Departement departement;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Niveau niveau;

    @Column(name = "salaire_min", precision = 12, scale = 3)
    private BigDecimal salaireMin;

    @Column(name = "salaire_max", precision = 12, scale = 3)
    private BigDecimal salaireMax;
}
