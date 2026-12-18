package com.airport.common.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

/**
 * Who is calling the API, read from the JWT checked by Spring Security.
 * Used to sign history lines ("statut changé par operations@airport.tn").
 */
public final class CurrentUser {

    public static final String SYSTEM = "système";

    private CurrentUser() {
    }

    /** Email of the logged-in user, or "système" (startup tasks, tests, public routes). */
    public static String email() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwt) {
            String email = jwt.getToken().getClaimAsString("email");
            return email != null ? email : SYSTEM;
        }
        return SYSTEM;
    }

    /** Id of the logged-in user (JWT subject), or null. */
    public static Long id() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwt) {
            try {
                return Long.valueOf(jwt.getToken().getSubject());
            } catch (NumberFormatException ex) {
                return null;
            }
        }
        return null;
    }
}
