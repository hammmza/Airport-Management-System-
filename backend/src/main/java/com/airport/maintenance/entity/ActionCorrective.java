package com.airport.maintenance.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/** A corrective action decided after an inspection finding or an incident (exactly one of the two). */
@Entity
@Table(name = "action_corrective")
@Getter
@Setter
@NoArgsConstructor
public class ActionCorrective {

    public enum Statut { A_FAIRE, EN_COURS, REALISEE, VERIFIEE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "constat_id")
    private ConstatInspection constat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "incident_id")
    private Incident incident;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(nullable = false, length = 150)
    private String responsable;

    @Column(nullable = false)
    private LocalDate echeance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Statut statut = Statut.A_FAIRE;

    @Column(name = "date_realisation")
    private LocalDate dateRealisation;

    /** true once the action is done (realised or verified). */
    public boolean estFaite() {
        return statut == Statut.REALISEE || statut == Statut.VERIFIEE;
    }
}
