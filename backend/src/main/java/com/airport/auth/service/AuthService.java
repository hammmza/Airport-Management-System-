package com.airport.auth.service;

import com.airport.auth.dto.LoginRequest;
import com.airport.auth.dto.LoginResponse;
import com.airport.auth.dto.UtilisateurConnecteResponse;
import com.airport.auth.entity.Utilisateur;
import com.airport.auth.repository.UtilisateurRepository;
import com.airport.auth.security.JwtService;
import com.airport.common.exception.UnauthorizedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Login rules:
 *  - the email is not case-sensitive;
 *  - the password is compared with its BCrypt hash (the password is never stored);
 *  - an unknown email and a wrong password give the SAME message, so nobody can
 *    use the login form to find out which emails have an account;
 *  - a disabled account (actif = false) cannot log in;
 *  - a successful login updates "derniere_connexion".
 */
@Service
public class AuthService {

    static final String MESSAGE_IDENTIFIANTS_INVALIDES = "Email ou mot de passe incorrect.";
    static final String MESSAGE_COMPTE_DESACTIVE = "Ce compte est désactivé. Contactez un administrateur.";

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final Clock clock;

    /**
     * Hash of a random value, compared when the email is unknown: the answer then takes
     * as long as for a known email (BCrypt is slow), so the response time reveals nothing.
     */
    private final String hashFactice;

    public AuthService(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService, Clock clock) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.clock = clock;
        this.hashFactice = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        Optional<Utilisateur> found =
                utilisateurRepository.findWithPermissionsByEmailIgnoreCase(request.email().trim());

        String hash = found.map(Utilisateur::getMotDePasseHash).orElse(null);
        boolean passwordOk = passwordEncoder.matches(request.motDePasse(), hash != null ? hash : hashFactice);
        if (found.isEmpty() || hash == null || !passwordOk) {
            throw new UnauthorizedException(MESSAGE_IDENTIFIANTS_INVALIDES);
        }

        Utilisateur utilisateur = found.get();
        if (!Boolean.TRUE.equals(utilisateur.getActif())) {
            throw new UnauthorizedException(MESSAGE_COMPTE_DESACTIVE);
        }

        utilisateur.setDerniereConnexion(LocalDateTime.now(clock));
        JwtService.Token token = jwtService.createToken(utilisateur);
        return new LoginResponse(token.value(), token.expiresAt(), UtilisateurConnecteResponse.from(utilisateur));
    }

    /**
     * The user of a valid token, read again from the database: a disabled account
     * is refused even if its token has not expired yet.
     */
    @Transactional(readOnly = true)
    public UtilisateurConnecteResponse currentUser(Long utilisateurId) {
        Utilisateur utilisateur = utilisateurRepository.findWithPermissionsById(utilisateurId)
                .filter(u -> Boolean.TRUE.equals(u.getActif()))
                .orElseThrow(() -> new UnauthorizedException("Session invalide. Reconnectez-vous."));
        return UtilisateurConnecteResponse.from(utilisateur);
    }
}
