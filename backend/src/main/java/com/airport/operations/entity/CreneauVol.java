package com.airport.operations.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A runway slot: the runway is reserved for a take-off or a landing during [debut, fin). */
@Entity
@Table(name = "creneau_vol")
@Getter
@Setter
@NoArgsConstructor
public class CreneauVol extends AffectationPeriode {

    public enum TypeMouvement { DECOLLAGE, ATTERRISSAGE }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vol_id", nullable = false)
    private Vol vol;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "piste_id", nullable = false)
    private Piste piste;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_mouvement", nullable = false, length = 20)
    private TypeMouvement typeMouvement;
}
