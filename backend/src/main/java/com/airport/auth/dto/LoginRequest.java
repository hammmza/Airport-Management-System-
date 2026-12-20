package com.airport.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Body of POST /api/auth/login. */
public record LoginRequest(
        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "L'email n'est pas valide")
        @Size(max = 150)
        String email,

        @NotBlank(message = "Le mot de passe est obligatoire")
        @Size(max = 100)
        String motDePasse
) {
    /** The password must never appear in a log, even by accident. */
    @Override
    public String toString() {
        return "LoginRequest[email=" + email + ", motDePasse=***]";
    }
}
