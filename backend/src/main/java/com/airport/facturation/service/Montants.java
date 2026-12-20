package com.airport.facturation.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Amount calculations of the billing module (3 decimals: Tunisian dinar).
 *   HT  = quantity x unit price
 *   TVA = HT x rate / 100
 *   TTC = HT + TVA
 */
public final class Montants {

    public static final int ECHELLE = 3;

    private Montants() {
    }

    /** The three amounts of a line: [HT, TVA, TTC]. */
    public static BigDecimal[] ligne(BigDecimal quantite, BigDecimal prixUnitaire, BigDecimal tauxTva) {
        BigDecimal ht = quantite.multiply(prixUnitaire).setScale(ECHELLE, RoundingMode.HALF_UP);
        return depuisHt(ht, tauxTva);
    }

    /** [HT, TVA, TTC] from an amount without tax. */
    public static BigDecimal[] depuisHt(BigDecimal ht, BigDecimal tauxTva) {
        BigDecimal montantHt = ht.setScale(ECHELLE, RoundingMode.HALF_UP);
        BigDecimal tva = montantHt.multiply(tauxTva).divide(BigDecimal.valueOf(100), ECHELLE, RoundingMode.HALF_UP);
        return new BigDecimal[] {montantHt, tva, montantHt.add(tva)};
    }

    public static BigDecimal arrondi(BigDecimal montant) {
        return montant.setScale(ECHELLE, RoundingMode.HALF_UP);
    }
}
