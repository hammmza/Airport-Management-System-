package com.airport.maintenance.entity;

import com.airport.operations.entity.Terminal;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** An emergency drill (fire, evacuation, aircraft crash...). */
@Entity
@Table(name = "exercice_urgence")
@Getter
@Setter
@NoArgsConstructor
public class ExerciceUrgence {

    public enum Type { INCENDIE, EVACUATION, CRASH_AVION, ALERTE_BOMBE, SANITAIRE, AUTRE }
    public enum Statut { PLANIFIE, REALISE, ANNULE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String intitule;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_exercice", nullable = false, length = 15)
    private Type typeExercice;

    @Column(name = "date_heure", nullable = false)
    private LocalDateTime dateHeure;

    @Column(nullable = false, length = 150)
    private String lieu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "terminal_id")
    private Terminal terminal;

    @Column(name = "duree_minutes")
    private Integer dureeMinutes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Statut statut = Statut.PLANIFIE;

    @Column(length = 1000)
    private String bilan;
}
