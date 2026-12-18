package com.airport.auth.dto;

import java.time.Instant;

/** Answer of a successful login: the token to send in every request, and the user. */
public record LoginResponse(
        String token,
        Instant expireLe,
        UtilisateurConnecteResponse utilisateur
) {
    /** The token gives access to the account: keep it out of the logs. */
    @Override
    public String toString() {
        return "LoginResponse[token=***, expireLe=" + expireLe + ", utilisateur=" + utilisateur + "]";
    }
}
