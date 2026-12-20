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

/** A ground-handling task of a turnaround, done by a handling company, possibly with a vehicle. */
@Entity
@Table(name = "tache_sol")
@Getter
@Setter
@NoArgsConstructor
public class TacheSol {

    public enum Type { NETTOYAGE, AVITAILLEMENT, CATERING, BAGAGES, REPOUSSAGE, PASSERELLE }

    public enum Statut { PLANIFIEE, EN_COURS, TERMINEE, ANNULEE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "escale_id", nullable = false)
    private EscaleAvion escale;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "societe_handling_id", nullable = false)
    private SocieteHandling societe;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "engin_id")
    private EnginPiste engin;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_tache", nullable = false, length = 20)
    private Type typeTache;

    @Column(name = "debut_prevu", nullable = false)
    private LocalDateTime debutPrevu;

    @Column(name = "fin_prevue", nullable = false)
    private LocalDateTime finPrevue;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Statut statut = Statut.PLANIFIEE;
}
