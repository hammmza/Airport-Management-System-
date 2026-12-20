package com.airport.parking.service;

import com.airport.parking.entity.TarifParking;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Parking fee calculation (simulation, no real payment):
 *  1. the first franchiseMinutes are free (whole stay free if shorter);
 *  2. otherwise each STARTED hour costs prixHeure (61 min = 2 hours);
 *  3. each full day of 24 hours costs plafondJour, and the hours of the
 *     last day never cost more than plafondJour.
 *
 * Example with 2 DT/hour, 15 DT/day, 15 free minutes:
 *   10 min -> 0 ; 1 h 10 -> 4 DT ; 9 h -> 15 DT (cap) ; 26 h -> 15 + 4 = 19 DT.
 */
public final class FraisStationnement {

    private FraisStationnement() {
    }

    public static BigDecimal calculer(TarifParking tarif, LocalDateTime entree, LocalDateTime sortie) {
        long minutes = Math.max(0, Duration.between(entree, sortie).toMinutes());
        if (minutes <= tarif.getFranchiseMinutes()) {
            return BigDecimal.ZERO.setScale(3, RoundingMode.HALF_UP);
        }
        long heuresCommencees = (minutes + 59) / 60;
        long joursComplets = heuresCommencees / 24;
        long heuresRestantes = heuresCommencees % 24;

        BigDecimal jours = tarif.getPlafondJour().multiply(BigDecimal.valueOf(joursComplets));
        BigDecimal reste = tarif.getPrixHeure().multiply(BigDecimal.valueOf(heuresRestantes))
                .min(tarif.getPlafondJour());
        return jours.add(reste).setScale(3, RoundingMode.HALF_UP);
    }
}
