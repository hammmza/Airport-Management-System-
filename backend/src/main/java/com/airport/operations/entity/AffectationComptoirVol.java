package com.airport.operations.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A check-in counter opened for a flight during [debut, fin). */
@Entity
@Table(name = "affectation_comptoir_vol")
@Getter
@Setter
@NoArgsConstructor
public class AffectationComptoirVol extends AffectationPeriode {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vol_id", nullable = false)
    private Vol vol;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "comptoir_id", nullable = false)
    private ComptoirEnregistrement comptoir;
}
