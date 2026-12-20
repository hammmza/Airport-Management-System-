package com.airport.maintenance.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/** A preventive maintenance plan: an equipment is serviced every N days. */
@Entity
@Table(name = "plan_maintenance")
@Getter
@Setter
@NoArgsConstructor
public class PlanMaintenance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipement_id", nullable = false)
    private Equipement equipement;

    @Column(nullable = false, length = 150)
    private String libelle;

    @Column(name = "frequence_jours", nullable = false)
    private Integer frequenceJours;

    @Column(name = "duree_estimee_heures", precision = 6, scale = 2)
    private BigDecimal dureeEstimeeHeures;

    @Column(name = "derniere_execution")
    private LocalDate derniereExecution;

    @Column(name = "prochaine_echeance", nullable = false)
    private LocalDate prochaineEcheance;

    @Column(nullable = false)
    private boolean actif = true;
}
