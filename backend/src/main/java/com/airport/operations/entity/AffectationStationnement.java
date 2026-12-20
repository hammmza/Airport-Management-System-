package com.airport.operations.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** An aircraft parked on a stand during [debut, fin), optionally for a given flight. */
@Entity
@Table(name = "affectation_stationnement_avion")
@Getter
@Setter
@NoArgsConstructor
public class AffectationStationnement extends AffectationPeriode {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "poste_id", nullable = false)
    private PosteStationnement poste;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "avion_id", nullable = false)
    private Avion avion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vol_id")
    private Vol vol;
}
