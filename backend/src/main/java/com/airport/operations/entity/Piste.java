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

/** A runway (01/19...). Take-off and landing slots (creneau_vol) must not overlap on it. */
@Entity
@Table(name = "piste")
@Getter
@Setter
@NoArgsConstructor
public class Piste {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String code;

    @Column(name = "longueur_m", nullable = false)
    private Integer longueurM;

    @Column(name = "largeur_m", nullable = false)
    private Integer largeurM;

    @Column(length = 30)
    private String revetement;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutRessource statut = StatutRessource.DISPONIBLE;
}
