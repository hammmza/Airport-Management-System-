package com.airport.fret.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** One step of a shipment's tracking (status change, place, comment). */
@Entity
@Table(name = "historique_fret")
@Getter
@Setter
@NoArgsConstructor
public class HistoriqueFret {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "expedition_id", nullable = false)
    private ExpeditionFret expedition;

    @Enumerated(EnumType.STRING)
    @Column(name = "ancien_statut", length = 20)
    private ExpeditionFret.Statut ancienStatut;

    @Enumerated(EnumType.STRING)
    @Column(name = "nouveau_statut", nullable = false, length = 20)
    private ExpeditionFret.Statut nouveauStatut;

    @Column(name = "date_heure", nullable = false)
    private LocalDateTime dateHeure;

    @Column(length = 100)
    private String lieu;

    @Column(length = 300)
    private String commentaire;

    @Column(length = 150)
    private String auteur;
}
