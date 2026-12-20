package com.airport.maintenance.entity;

import com.airport.rh.entity.Employe;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** A work order: corrective (after an incident) or preventive (from a plan). */
@Entity
@Table(name = "ordre_travail")
@Getter
@Setter
@NoArgsConstructor
public class OrdreTravail {

    public enum Type { CORRECTIF, PREVENTIF }
    public enum Priorite { BASSE, NORMALE, HAUTE, URGENTE }
    public enum Statut { OUVERT, PLANIFIE, EN_COURS, TERMINE, ANNULE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String numero;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipement_id", nullable = false)
    private Equipement equipement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "incident_id")
    private Incident incident;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id")
    private PlanMaintenance plan;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_ordre", nullable = false, length = 10)
    private Type typeOrdre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Priorite priorite;

    @Column(nullable = false, length = 500)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "technicien_id")
    private Employe technicien;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_prevue")
    private LocalDate datePrevue;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Statut statut = Statut.OUVERT;

    @Column(name = "date_debut")
    private LocalDateTime dateDebut;

    @Column(name = "date_fin")
    private LocalDateTime dateFin;

    /** true while the order still has to be done. */
    public boolean estOuvert() {
        return statut == Statut.OUVERT || statut == Statut.PLANIFIE || statut == Statut.EN_COURS;
    }
}
