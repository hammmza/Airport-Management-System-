package com.airport.parking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** A rental car. */
@Entity
@Table(name = "vehicule_location")
@Getter
@Setter
@NoArgsConstructor
public class VehiculeLocation {

    public enum Categorie { ECONOMIQUE, COMPACTE, BERLINE, SUV, UTILITAIRE }

    public enum Statut { DISPONIBLE, EN_MAINTENANCE, RETIRE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 15)
    private String immatriculation;

    @Column(nullable = false, length = 40)
    private String marque;

    @Column(nullable = false, length = 40)
    private String modele;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Categorie categorie;

    @Column(name = "tarif_jour", nullable = false, precision = 10, scale = 3)
    private BigDecimal tarifJour;

    @Column(nullable = false)
    private Integer kilometrage = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Statut statut = Statut.DISPONIBLE;
}
