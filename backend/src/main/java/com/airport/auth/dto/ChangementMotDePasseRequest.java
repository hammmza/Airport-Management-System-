package com.airport.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Body of PUT /api/auth/mon-compte/mot-de-passe: the logged-in user changes his own password. */
public record ChangementMotDePasseRequest(
        @NotBlank String ancienMotDePasse,
        @NotBlank @Size(min = 8, max = 100, message = "8 caractères minimum") String nouveauMotDePasse) {

    /** Never print the passwords (logs, debugger). */
    @Override
    public String toString() {
        return "ChangementMotDePasseRequest[***]";
    }
}
