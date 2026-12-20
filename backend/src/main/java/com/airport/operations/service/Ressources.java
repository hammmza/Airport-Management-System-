package com.airport.operations.service;

import com.airport.common.exception.BusinessRuleException;
import com.airport.common.util.Enums;
import com.airport.operations.entity.StatutRessource;
import com.airport.operations.entity.TypeAcces;

/** Helpers shared by the infrastructure services (gates, stands, runways...). */
final class Ressources {

    private Ressources() {
    }

    /** Status sent by Angular, DISPONIBLE when empty. */
    static StatutRessource statut(String value) {
        StatutRessource statut = Enums.parse(StatutRessource.class, value, "Statut");
        return statut != null ? statut : StatutRessource.DISPONIBLE;
    }

    static TypeAcces typeAcces(String value) {
        TypeAcces type = Enums.parse(TypeAcces.class, value, "Type");
        return type != null ? type : TypeAcces.CONTACT;
    }

    /** A closed or maintained resource cannot receive a new assignment. */
    static void verifierDisponible(StatutRessource statut, String libelle) {
        if (statut != StatutRessource.DISPONIBLE) {
            throw new BusinessRuleException(libelle + " n'est pas disponible (" + statut + ").");
        }
    }
}
