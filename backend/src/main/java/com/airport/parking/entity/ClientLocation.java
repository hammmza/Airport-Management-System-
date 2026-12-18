package com.airport.parking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/** A car-rental customer. */
@Entity
@Table(name = "client_location")
@Getter
@Setter
@NoArgsConstructor
public class ClientLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nom;

    @Column(nullable = false, length = 80)
    private String prenom;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(length = 20)
    private String telephone;

    @Column(name = "numero_permis", nullable = false, unique = true, length = 30)
    private String numeroPermis;

    @Column(name = "date_permis", nullable = false)
    private LocalDate datePermis;
}
