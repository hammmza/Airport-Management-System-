package com.airport.operations.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A maintenance hangar that can hold several aircraft at the same time (capaciteAvions). */
@Entity
@Table(name = "hangar")
@Getter
@Setter
@NoArgsConstructor
public class Hangar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String code;

    @Column(nullable = false, length = 80)
    private String nom;

    @Column(name = "capacite_avions", nullable = false)
    private Integer capaciteAvions;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutRessource statut = StatutRessource.DISPONIBLE;
}
