package com.airport.operations.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** An aircraft type (A320neo, B737-800...). Its seat count limits the capacity of a flight. */
@Entity
@Table(name = "modele_avion")
@Getter
@Setter
@NoArgsConstructor
public class ModeleAvion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String code;

    @Column(nullable = false, length = 60)
    private String constructeur;

    @Column(nullable = false, length = 60)
    private String designation;

    @Column(name = "capacite_economique", nullable = false)
    private Integer capaciteEconomique;

    @Column(name = "capacite_affaires", nullable = false)
    private Integer capaciteAffaires = 0;

    @Column(name = "autonomie_km")
    private Integer autonomieKm;

    public int capaciteTotale() {
        return capaciteEconomique + capaciteAffaires;
    }
}
