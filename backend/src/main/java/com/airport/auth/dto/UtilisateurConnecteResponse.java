package com.airport.auth.dto;

import com.airport.auth.entity.Utilisateur;

import java.util.List;

/**
 * The logged-in user, as Angular needs it: who it is and what it may do.
 * Angular uses "permissions" only to show or hide buttons; the real check
 * is always done again by the backend.
 */
public record UtilisateurConnecteResponse(
        Long id,
        String email,
        String nom,
        String prenom,
        List<String> roles,
        List<String> permissions
) {
    public static UtilisateurConnecteResponse from(Utilisateur utilisateur) {
        return new UtilisateurConnecteResponse(
                utilisateur.getId(),
                utilisateur.getEmail(),
                utilisateur.getNom(),
                utilisateur.getPrenom(),
                List.copyOf(utilisateur.getRoleCodes()),
                List.copyOf(utilisateur.getPermissionCodes()));
    }
}
