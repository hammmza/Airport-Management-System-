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

/**
 * A turnaround: the time an aircraft spends at the airport between an arriving
 * and a departing flight (cleaning, fuel, catering, checks).
 */
@Entity
@Table(name = "escale_avion")
@Getter
@Setter
@NoArgsConstructor
public class EscaleAvion {

    public enum Statut { PREVUE, EN_COURS, TERMINEE, ANNULEE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "avion_id", nullable = false)
    private Avion avion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vol_arrivee_id")
    private Vol volArrivee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vol_depart_id")
    private Vol volDepart;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "poste_id")
    private PosteStationnement poste;

    @Column(name = "arrivee_prevue", nullable = false)
    private LocalDateTime arriveePrevue;

    @Column(name = "depart_prevu", nullable = false)
    private LocalDateTime departPrevu;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Statut statut = Statut.PREVUE;
}
