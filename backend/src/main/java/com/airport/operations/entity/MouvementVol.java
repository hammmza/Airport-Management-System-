package com.airport.operations.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** One line of a flight's history: creation, status change, new schedule, new aircraft. */
@Entity
@Table(name = "mouvement_vol")
@Getter
@Setter
@NoArgsConstructor
public class MouvementVol {

    public enum Type { CREATION, STATUT, HORAIRE, AVION }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vol_id", nullable = false)
    private Vol vol;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_mouvement", nullable = false, length = 20)
    private Type typeMouvement;

    @Enumerated(EnumType.STRING)
    @Column(name = "ancien_statut", length = 20)
    private StatutVol ancienStatut;

    @Enumerated(EnumType.STRING)
    @Column(name = "nouveau_statut", length = 20)
    private StatutVol nouveauStatut;

    @Column(name = "date_heure", nullable = false)
    private LocalDateTime dateHeure;

    @Column(length = 300)
    private String commentaire;

    @Column(length = 150)
    private String auteur;
}
