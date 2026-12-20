package com.airport.parking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** One trip of a shuttle line, with its vehicle and driver. */
@Entity
@Table(name = "course_navette")
@Getter
@Setter
@NoArgsConstructor
public class CourseNavette {

    public enum Statut { PLANIFIEE, EN_COURS, TERMINEE, ANNULEE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ligne_id", nullable = false)
    private LigneNavette ligne;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicule_id", nullable = false)
    private VehiculeTransport vehicule;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "conducteur_id", nullable = false)
    private ConducteurTransport conducteur;

    @Column(name = "depart_prevu", nullable = false)
    private LocalDateTime departPrevu;

    @Column(name = "arrivee_prevue", nullable = false)
    private LocalDateTime arriveePrevue;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Statut statut = Statut.PLANIFIEE;
}
