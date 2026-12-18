package com.airport.parking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A car park of the airport (P1 short stay, P3 long stay...). */
@Entity
@Table(name = "parking_voiture")
@Getter
@Setter
@NoArgsConstructor
public class ParkingVoiture {

    public enum Type { MINUTE, COURTE_DUREE, LONGUE_DUREE, PERSONNEL }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String code;

    @Column(nullable = false, length = 100)
    private String nom;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_parking", nullable = false, length = 20)
    private Type typeParking;

    /** Maximum number of vehicles inside at the same time. */
    @Column(nullable = false)
    private Integer capacite;

    @Column(nullable = false)
    private Boolean couvert = false;

    @Column(nullable = false)
    private Boolean actif = true;
}
