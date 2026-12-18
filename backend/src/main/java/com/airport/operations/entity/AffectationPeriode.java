package com.airport.operations.entity;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Common part of every time-slot assignment (gate, counter, carousel, stand, hangar, runway slot):
 * an id and a period [debut, fin). @MappedSuperclass = no table of its own, the columns are
 * copied into each subclass table.
 */
@MappedSuperclass
@Getter
@Setter
public abstract class AffectationPeriode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime debut;

    @Column(nullable = false)
    private LocalDateTime fin;
}
