package com.airport.parking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A stop served by shuttles (terminal, car park, hotel, city centre). */
@Entity
@Table(name = "arret_transport")
@Getter
@Setter
@NoArgsConstructor
public class ArretTransport {

    public enum Type { TERMINAL, PARKING, HOTEL, VILLE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String code;

    @Column(nullable = false, length = 100)
    private String nom;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_arret", nullable = false, length = 20)
    private Type typeArret;

    @Column(length = 200)
    private String adresse;
}
