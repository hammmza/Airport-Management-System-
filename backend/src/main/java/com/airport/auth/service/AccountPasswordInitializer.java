package com.airport.auth.service;

import com.airport.auth.entity.Utilisateur;
import com.airport.auth.repository.UtilisateurRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Assigns an initial password to seeded accounts without storing credentials in source files.
 *
 * At startup, if INITIAL_ACCOUNT_PASSWORD is defined (8 characters minimum),
 * every account that has no password hash yet receives its BCrypt hash.
 * Accounts that already have a password are never modified.
 */
@Component
public class AccountPasswordInitializer implements ApplicationRunner {

    static final int MIN_LENGTH = 8;

    private static final Logger log = LoggerFactory.getLogger(AccountPasswordInitializer.class);

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final String initialAccountPassword;

    public AccountPasswordInitializer(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder,
                                      @Value("${app.initial-account-password:}") String initialAccountPassword) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.initialAccountPassword = initialAccountPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        List<Utilisateur> sansMotDePasse = utilisateurRepository.findByMotDePasseHashIsNull();
        if (sansMotDePasse.isEmpty()) {
            return;
        }
        if (initialAccountPassword == null || initialAccountPassword.isBlank()) {
            log.warn("{} compte(s) n'ont pas encore de mot de passe et ne peuvent pas se connecter. "
                    + "Définissez $env:INITIAL_ACCOUNT_PASSWORD (8 caractères minimum) puis redémarrez le backend.",
                    sansMotDePasse.size());
            return;
        }
        if (initialAccountPassword.length() < MIN_LENGTH) {
            log.warn("INITIAL_ACCOUNT_PASSWORD est trop court ({} caractères minimum) : aucun mot de passe n'a été défini.",
                    MIN_LENGTH);
            return;
        }
        String hash = passwordEncoder.encode(initialAccountPassword);
        sansMotDePasse.forEach(utilisateur -> utilisateur.setMotDePasseHash(hash));
        log.info("Mot de passe initial défini pour {} compte(s).", sansMotDePasse.size());
    }
}
