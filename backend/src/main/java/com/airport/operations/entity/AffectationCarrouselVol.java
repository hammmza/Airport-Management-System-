package com.airport.operations.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A baggage carousel used for an arriving flight during [debut, fin). */
@Entity
@Table(name = "affectation_carrousel_vol")
@Getter
@Setter
@NoArgsConstructor
public class AffectationCarrouselVol extends AffectationPeriode {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vol_id", nullable = false)
    private Vol vol;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "carrousel_id", nullable = false)
    private CarrouselBagage carrousel;
}
