package com.airport.parking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A transport company (taxis, buses, shuttles, ride-hailing). */
@Entity
@Table(name = "prestataire_transport")
@Getter
@Setter
@NoArgsConstructor
public class PrestataireTransport {

    public enum Type { TAXI, BUS, NAVETTE, VTC }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nom;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_prestation", nullable = false, length = 20)
    private Type typePrestation;

    @Column(length = 20)
    private String telephone;

    @Column(length = 150)
    private String email;

    @Column(nullable = false)
    private Boolean actif = true;
}
