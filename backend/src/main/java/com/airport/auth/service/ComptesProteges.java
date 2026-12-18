package com.airport.auth.service;

import com.airport.auth.entity.Utilisateur;
import com.airport.auth.repository.UtilisateurRepository;
import com.airport.common.util.CurrentUser;
import org.springframework.stereotype.Component;

/**
 * The two protected levels of accounts:
 *  - SUPER_ADMIN: one account (SUPERADMIN_EMAIL), which nobody can delete, deactivate
 *    or take the role from, and which manages everything, including the ADMIN accounts;
 *  - ADMIN: manages the other accounts, but not the ADMIN and SUPER_ADMIN accounts.
 *
 * The caller is read again from the database (not from the token), so a role
 * removed a minute ago is already taken into account.
 */
@Component
public class ComptesProteges {

    public static final String SUPER_ADMIN = "SUPER_ADMIN";
    public static final String ADMIN = "ADMIN";

    private final UtilisateurRepository utilisateurRepository;

    public ComptesProteges(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    /** True when the logged-in user is the (active) super administrator. */
    public boolean acteurEstSuperAdmin() {
        Long id = CurrentUser.id();
        return id != null && utilisateurRepository.findById(id)
                .filter(u -> Boolean.TRUE.equals(u.getActif()))
                .map(ComptesProteges::estSuperAdmin)
                .orElse(false);
    }

    public static boolean estSuperAdmin(Utilisateur utilisateur) {
        return utilisateur.getRoleCodes().contains(SUPER_ADMIN);
    }

    /** ADMIN or SUPER_ADMIN: an account that only the super administrator may manage. */
    public static boolean estAdministrateur(Utilisateur utilisateur) {
        return utilisateur.getRoleCodes().contains(ADMIN) || estSuperAdmin(utilisateur);
    }
}
