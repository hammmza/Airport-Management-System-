package com.airport.parking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** One stop of a shuttle line, at a given position and time from the start. */
@Entity
@Table(name = "arret_ligne_navette")
@Getter
@Setter
@NoArgsConstructor
public class ArretLigneNavette {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ligne_id", nullable = false)
    private LigneNavette ligne;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "arret_id", nullable = false)
    private ArretTransport arret;

    @Column(nullable = false)
    private Integer ordre;

    @Column(name = "minutes_depuis_depart", nullable = false)
    private Integer minutesDepuisDepart = 0;
}
