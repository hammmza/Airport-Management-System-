package com.airport.common.util;

import com.airport.common.exception.BusinessRuleException;

/** Reads an enum value sent as text by Angular, with a clear message when it is unknown. */
public final class Enums {

    private Enums() {
    }

    public static <E extends Enum<E>> E parse(Class<E> type, String value, String libelle) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Enum.valueOf(type, value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BusinessRuleException(libelle + " inconnu : " + value);
        }
    }

    /** Same as parse, but the value is mandatory. */
    public static <E extends Enum<E>> E required(Class<E> type, String value, String libelle) {
        E parsed = parse(type, value, libelle);
        if (parsed == null) {
            throw new BusinessRuleException(libelle + " obligatoire.");
        }
        return parsed;
    }
}
