package com.airport.maintenance.entity;

import com.airport.operations.entity.Terminal;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/** A planned or done inspection of a part of the airport. */
@Entity
@Table(name = "inspection_aeroport")
@Getter
@Setter
@NoArgsConstructor
public class InspectionAeroport {

    public enum Type { PISTE, TERMINAL, SURETE, INCENDIE, ENVIRONNEMENT }
    public enum Statut { PLANIFIEE, REALISEE, CLOTUREE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String reference;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_inspection", nullable = false, length = 15)
    private Type typeInspection;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "terminal_id")
    private Terminal terminal;

    @Column(name = "zone_inspectee", nullable = false, length = 150)
    private String zoneInspectee;

    @Column(name = "date_inspection", nullable = false)
    private LocalDate dateInspection;

    @Column(nullable = false, length = 150)
    private String inspecteur;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Statut statut = Statut.PLANIFIEE;

    @Column(length = 1000)
    private String conclusion;
}
