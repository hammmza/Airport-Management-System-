package com.airport.parking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A shuttle line: an ordered list of stops (arret_ligne_navette). */
@Entity
@Table(name = "ligne_navette")
@Getter
@Setter
@NoArgsConstructor
public class LigneNavette {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String code;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(name = "frequence_minutes", nullable = false)
    private Integer frequenceMinutes;

    @Column(nullable = false)
    private Boolean actif = true;
}
