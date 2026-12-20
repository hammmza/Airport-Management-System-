package com.airport.common.crud;

/**
 * One figure of a dashboard ("Vols du jour : 12").
 * Every module dashboard answers a list of these; Angular displays them as cards.
 *
 * @param ton colour of the card: "info", "success", "warning", "danger" or "neutral"
 */
public record Indicateur(String libelle, String valeur, String detail, String ton) {

    public static Indicateur of(String libelle, Object valeur, String detail, String ton) {
        return new Indicateur(libelle, String.valueOf(valeur), detail, ton);
    }
}
