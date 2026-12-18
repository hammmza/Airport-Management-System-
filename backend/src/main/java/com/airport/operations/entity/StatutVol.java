package com.airport.operations.entity;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Status of a flight. The values must match the CHECK constraint on vol.statut (V1).
 *
 * Allowed changes (anything else is refused with a 409):
 *   PROGRAMME    -> RETARDE, EMBARQUEMENT, ANNULE
 *   RETARDE      -> PROGRAMME, EMBARQUEMENT, ANNULE
 *   EMBARQUEMENT -> PARTI, RETARDE, ANNULE
 *   PARTI        -> ARRIVE
 *   ARRIVE, ANNULE: final
 */
public enum StatutVol {
    PROGRAMME,
    EMBARQUEMENT,
    RETARDE,
    PARTI,
    ARRIVE,
    ANNULE;

    private static final Map<StatutVol, Set<StatutVol>> TRANSITIONS = Map.of(
            PROGRAMME, EnumSet.of(RETARDE, EMBARQUEMENT, ANNULE),
            RETARDE, EnumSet.of(PROGRAMME, EMBARQUEMENT, ANNULE),
            EMBARQUEMENT, EnumSet.of(PARTI, RETARDE, ANNULE),
            PARTI, EnumSet.of(ARRIVE),
            ARRIVE, EnumSet.noneOf(StatutVol.class),
            ANNULE, EnumSet.noneOf(StatutVol.class));

    public boolean peutPasserA(StatutVol suivant) {
        return TRANSITIONS.get(this).contains(suivant);
    }

    /** A flight that still uses resources (gate, aircraft, crew). */
    public boolean estActif() {
        return this != ANNULE;
    }
}
