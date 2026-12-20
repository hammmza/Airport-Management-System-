package com.airport.parking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A vehicle of a transport company. It never drives two overlapping trips. */
@Entity
@Table(name = "vehicule_transport")
@Getter
@Setter
@NoArgsConstructor
public class VehiculeTransport {

    public enum Type { BERLINE, VAN, MINIBUS, BUS }

    public enum Statut { DISPONIBLE, EN_MAINTENANCE, RETIRE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 15)
    private String immatriculation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "prestataire_id", nullable = false)
    private PrestataireTransport prestataire;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_vehicule", nullable = false, length = 20)
    private Type typeVehicule;

    @Column(nullable = false)
    private Integer capacite;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Statut statut = Statut.DISPONIBLE;
}
