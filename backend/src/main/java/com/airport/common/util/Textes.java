package com.airport.common.util;

/** Small text helpers shared by the services. */
public final class Textes {

    private Textes() {
    }

    /** Codes are stored in upper case without spaces around: " tu " -> "TU"; blank -> null. */
    public static String majuscules(String value) {
        return value == null || value.isBlank() ? null : value.trim().toUpperCase();
    }

    /** Trims a free text; blank -> null. */
    public static String nettoyer(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
