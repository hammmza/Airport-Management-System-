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
 * Gives a password to the demo accounts, without writing it in any file.
 *
 * At startup, if the environment variable DEMO_PASSWORD is defined:
 *   $env:DEMO_PASSWORD = "..."   (8 characters minimum)
 * every account that has NO password yet receives the BCrypt hash of this value.
 * Accounts that already have a password are never changed, so the variable can be
 * removed after the first start.
 */
@Component
public class DemoPasswordInitializer implements ApplicationRunner {

    static final int MIN_LENGTH = 8;

    private static final Logger log = LoggerFactory.getLogger(DemoPasswordInitializer.class);

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final String demoPassword;

    public DemoPasswordInitializer(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder,
                                   @Value("${app.demo-password:}") String demoPassword) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.demoPassword = demoPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        List<Utilisateur> sansMotDePasse = utilisateurRepository.findByMotDePasseHashIsNull();
        if (sansMotDePasse.isEmpty()) {
            return;
        }
        if (demoPassword == null || demoPassword.isBlank()) {
            log.warn("{} compte(s) n'ont pas encore de mot de passe et ne peuvent pas se connecter. "
                    + "Définissez $env:DEMO_PASSWORD (8 caractères minimum) puis redémarrez le backend.",
                    sansMotDePasse.size());
            return;
        }
        if (demoPassword.length() < MIN_LENGTH) {
            log.warn("DEMO_PASSWORD est trop court ({} caractères minimum) : aucun mot de passe n'a été défini.",
                    MIN_LENGTH);
            return;
        }
        String hash = passwordEncoder.encode(demoPassword);
        sansMotDePasse.forEach(utilisateur -> utilisateur.setMotDePasseHash(hash));
        log.info("Mot de passe de démonstration défini pour {} compte(s).", sansMotDePasse.size());
    }
}
