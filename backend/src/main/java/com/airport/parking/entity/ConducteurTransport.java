package com.airport.parking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A driver of a transport company. A driver never drives two overlapping trips. */
@Entity
@Table(name = "conducteur_transport")
@Getter
@Setter
@NoArgsConstructor
public class ConducteurTransport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "prestataire_id", nullable = false)
    private PrestataireTransport prestataire;

    @Column(nullable = false, length = 80)
    private String nom;

    @Column(nullable = false, length = 80)
    private String prenom;

    @Column(name = "numero_permis", nullable = false, unique = true, length = 30)
    private String numeroPermis;

    @Column(length = 20)
    private String telephone;

    @Column(nullable = false)
    private Boolean actif = true;
}
