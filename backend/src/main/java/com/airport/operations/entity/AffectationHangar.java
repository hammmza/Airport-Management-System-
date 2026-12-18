package com.airport.operations.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** An aircraft kept in a hangar during [debut, fin) (maintenance, night storage...). */
@Entity
@Table(name = "affectation_hangar")
@Getter
@Setter
@NoArgsConstructor
public class AffectationHangar extends AffectationPeriode {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "hangar_id", nullable = false)
    private Hangar hangar;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "avion_id", nullable = false)
    private Avion avion;

    @Column(length = 150)
    private String motif;
}
