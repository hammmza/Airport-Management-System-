package com.airport.common.util;

import com.airport.common.exception.BusinessRuleException;

import java.time.LocalDateTime;

/**
 * Time-slot rules used by several modules (gates, parking spots, runways, shuttles...).
 *
 * Two periods [debut1, fin1) and [debut2, fin2) overlap when each one starts
 * before the other ends. Touching periods (fin1 == debut2) do NOT overlap:
 * a gate free at 10:00 can be taken from 10:00.
 */
public final class Periodes {

    private Periodes() {
    }

    public static boolean chevauchent(LocalDateTime debut1, LocalDateTime fin1,
                                      LocalDateTime debut2, LocalDateTime fin2) {
        return debut1.isBefore(fin2) && debut2.isBefore(fin1);
    }

    /** Throws a 409 when the end is not after the start. */
    public static void verifierOrdre(LocalDateTime debut, LocalDateTime fin, String libelle) {
        if (debut == null || fin == null || !fin.isAfter(debut)) {
            throw new BusinessRuleException(libelle + " : la fin doit être après le début.");
        }
    }
}
