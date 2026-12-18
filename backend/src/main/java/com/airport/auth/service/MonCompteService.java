package com.airport.auth.service;

import com.airport.admin.service.JournalSecuriteService;
import com.airport.auth.dto.ChangementMotDePasseRequest;
import com.airport.auth.entity.Utilisateur;
import com.airport.auth.repository.UtilisateurRepository;
import com.airport.common.exception.BusinessRuleException;
import com.airport.common.exception.UnauthorizedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * "Mon compte": every logged-in user changes his own password.
 * The old password is required, so a session left open is not enough to take over an account.
 * A wrong old password answers 409 (not 401: the session itself is still valid).
 */
@Service
public class MonCompteService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final JournalSecuriteService journal;

    public MonCompteService(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder,
                            JournalSecuriteService journal) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.journal = journal;
    }

    @Transactional
    public void changerMotDePasse(Long utilisateurId, ChangementMotDePasseRequest request) {
        Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId)
                .filter(u -> Boolean.TRUE.equals(u.getActif()))
                .orElseThrow(() -> new UnauthorizedException("Session invalide. Reconnectez-vous."));
        String hash = utilisateur.getMotDePasseHash();
        if (hash == null || !passwordEncoder.matches(request.ancienMotDePasse(), hash)) {
            journal.enregistrer("MOT_DE_PASSE_CHANGEMENT_REFUSE", "compte=" + utilisateur.getEmail(), 409);
            throw new BusinessRuleException("L'ancien mot de passe est incorrect.");
        }
        if (passwordEncoder.matches(request.nouveauMotDePasse(), hash)) {
            throw new BusinessRuleException("Le nouveau mot de passe doit être différent de l'ancien.");
        }
        utilisateur.setMotDePasseHash(passwordEncoder.encode(request.nouveauMotDePasse()));
        journal.enregistrer("MOT_DE_PASSE_MODIFIE", "compte=" + utilisateur.getEmail(), 200);
    }
}
