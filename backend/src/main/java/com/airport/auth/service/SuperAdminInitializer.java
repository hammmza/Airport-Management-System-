package com.airport.auth.service;

import com.airport.admin.service.JournalSecuriteService;
import com.airport.auth.entity.Role;
import com.airport.auth.entity.Utilisateur;
import com.airport.auth.repository.PermissionAppRepository;
import com.airport.auth.repository.RoleRepository;
import com.airport.auth.repository.UtilisateurRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Creates or updates THE super administrator at startup, without writing any secret in a file:
 *
 *   $env:SUPERADMIN_EMAIL    = "..."
 *   $env:SUPERADMIN_PASSWORD = "..."   (8 characters minimum, stored as a BCrypt hash)
 *
 * At each startup:
 *  - the role SUPER_ADMIN receives every permission (also the ones added by later migrations);
 *  - the account SUPERADMIN_EMAIL is created if needed, activated, given the role SUPER_ADMIN,
 *    and its password becomes SUPERADMIN_PASSWORD (the variable is the reference);
 *  - any other account holding SUPER_ADMIN loses it: there is only one super administrator.
 *
 * Missing variables: a clear warning in the log, the backend starts normally.
 */
@Component
@Order(10)
public class SuperAdminInitializer implements ApplicationRunner {

    static final int MIN_LENGTH = 8;

    private static final Logger log = LoggerFactory.getLogger(SuperAdminInitializer.class);

    private final UtilisateurRepository utilisateurRepository;
    private final RoleRepository roleRepository;
    private final PermissionAppRepository permissionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JournalSecuriteService journal;
    private final String email;
    private final String motDePasse;

    public SuperAdminInitializer(UtilisateurRepository utilisateurRepository, RoleRepository roleRepository,
                                 PermissionAppRepository permissionRepository, PasswordEncoder passwordEncoder,
                                 JournalSecuriteService journal,
                                 @Value("${app.superadmin.email:}") String email,
                                 @Value("${app.superadmin.password:}") String motDePasse) {
        this.utilisateurRepository = utilisateurRepository;
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.passwordEncoder = passwordEncoder;
        this.journal = journal;
        this.email = email == null ? "" : email.trim().toLowerCase();
        this.motDePasse = motDePasse;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Optional<Role> trouve = roleRepository.findByCode(ComptesProteges.SUPER_ADMIN);
        if (trouve.isEmpty()) {
            log.warn("Rôle SUPER_ADMIN absent de la base (migration V120 non appliquée) : "
                    + "aucun super administrateur n'a été configuré.");
            return;
        }
        Role role = trouve.get();
        role.getPermissions().addAll(permissionRepository.findAll());

        if (email.isBlank() || motDePasse == null || motDePasse.isBlank()) {
            log.warn("ATTENTION : SUPERADMIN_EMAIL et/ou SUPERADMIN_PASSWORD ne sont pas définis. "
                    + "Aucun super administrateur n'a été créé ni mis à jour. Définissez ces deux variables "
                    + "d'environnement (mot de passe : {} caractères minimum) puis redémarrez le backend.",
                    MIN_LENGTH);
            return;
        }
        if (motDePasse.length() < MIN_LENGTH) {
            log.warn("ATTENTION : SUPERADMIN_PASSWORD est trop court ({} caractères minimum) : "
                    + "le super administrateur n'a été ni créé ni mis à jour.", MIN_LENGTH);
            return;
        }
        if (!email.contains("@")) {
            log.warn("ATTENTION : SUPERADMIN_EMAIL n'est pas un email valide : "
                    + "le super administrateur n'a été ni créé ni mis à jour.");
            return;
        }

        // Only one super administrator: the role leaves the accounts with another email.
        for (Utilisateur ancien : utilisateurRepository.findAvecRole(ComptesProteges.SUPER_ADMIN)) {
            if (!email.equalsIgnoreCase(ancien.getEmail())) {
                ancien.getRoles().remove(role);
                log.warn("Le rôle SUPER_ADMIN a été retiré à {} : SUPERADMIN_EMAIL désigne un autre compte.",
                        ancien.getEmail());
                journal.enregistrer("SUPERADMIN_TRANSFERE", "ancien=" + ancien.getEmail() + " nouveau=" + email, 200);
            }
        }

        Utilisateur superAdmin = utilisateurRepository.findByEmail(email).orElse(null);
        boolean creation = superAdmin == null;
        if (creation) {
            superAdmin = new Utilisateur(email, "Administrateur", "Super");
        }
        superAdmin.setActif(true);
        superAdmin.getRoles().add(role);
        String hash = superAdmin.getMotDePasseHash();
        boolean motDePasseChange = hash == null || !passwordEncoder.matches(motDePasse, hash);
        if (motDePasseChange) {
            superAdmin.setMotDePasseHash(passwordEncoder.encode(motDePasse));
        }
        utilisateurRepository.save(superAdmin);

        log.info("Super administrateur {} : {}{}.", creation ? "créé" : "vérifié", email,
                motDePasseChange ? " (mot de passe mis à jour depuis SUPERADMIN_PASSWORD)" : "");
        if (creation || motDePasseChange) {
            journal.enregistrer(creation ? "SUPERADMIN_CREE" : "SUPERADMIN_MOT_DE_PASSE",
                    "compte=" + email + " (démarrage)", 200);
        }
    }
}
