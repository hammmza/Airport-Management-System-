package com.airport.rh.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** A time-clock entry: arrival, then departure. The delay is computed from the shift of the day. */
@Entity
@Table(name = "pointage")
@Getter
@Setter
@NoArgsConstructor
public class Pointage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employe_id", nullable = false)
    private Employe employe;

    @Column(name = "date_jour", nullable = false)
    private LocalDate dateJour;

    @Column(name = "heure_entree", nullable = false)
    private LocalDateTime heureEntree;

    @Column(name = "heure_sortie")
    private LocalDateTime heureSortie;

    @Column(name = "retard_minutes", nullable = false)
    private Integer retardMinutes = 0;
}
