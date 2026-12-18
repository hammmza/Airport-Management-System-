package com.airport.fret.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** A task to do on a shipment (security check, weighing, customs, loading...). */
@Entity
@Table(name = "tache_fret")
@Getter
@Setter
@NoArgsConstructor
public class TacheFret {

    public enum Type { CONTROLE_SURETE, PESEE, DOUANE, CHARGEMENT, DECHARGEMENT, LIVRAISON }

    public enum Statut { A_FAIRE, EN_COURS, FAITE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "expedition_id", nullable = false)
    private ExpeditionFret expedition;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_tache", nullable = false, length = 20)
    private Type typeTache;

    @Column(name = "assigne_a", length = 150)
    private String assigneA;

    private LocalDateTime echeance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Statut statut = Statut.A_FAIRE;

    @Column(length = 300)
    private String commentaire;
}
