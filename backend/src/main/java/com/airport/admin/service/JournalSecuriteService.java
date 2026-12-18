package com.airport.admin.service;

import com.airport.admin.entity.JournalAction;
import com.airport.admin.repository.JournalActionRepository;
import com.airport.common.util.CurrentUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.Clock;
import java.time.LocalDateTime;

/**
 * Sensitive actions on the accounts (password changed, ADMIN role given, refused attempt
 * on the super administrator...) written in journal_action with the type "SECURITE".
 *
 * Each line is written in its OWN transaction: a refused attempt is kept even though
 * the request itself is rolled back. Never writes a password. A failure to write
 * the log never breaks the user's request.
 */
@Service
public class JournalSecuriteService {

    public static final String METHODE = "SECURITE";

    private static final Logger log = LoggerFactory.getLogger(JournalSecuriteService.class);

    private final JournalActionRepository repository;
    private final Clock clock;
    private final TransactionTemplate nouvelleTransaction;

    public JournalSecuriteService(JournalActionRepository repository, Clock clock,
                                  PlatformTransactionManager transactionManager) {
        this.repository = repository;
        this.clock = clock;
        this.nouvelleTransaction = new TransactionTemplate(transactionManager);
        this.nouvelleTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    /**
     * @param action short code, for example "MOT_DE_PASSE_MODIFIE"
     * @param detail what was concerned, for example "compte=rh@airport.tn"
     * @param statut HTTP status of the outcome (200 done, 403 / 409 refused)
     */
    public void enregistrer(String action, String detail, int statut) {
        try {
            nouvelleTransaction.executeWithoutResult(tx -> {
                JournalAction ligne = new JournalAction();
                ligne.setUtilisateurEmail(CurrentUser.email());
                ligne.setMethode(METHODE);
                String chemin = action + (detail == null || detail.isBlank() ? "" : " " + detail);
                ligne.setChemin(chemin.length() > 250 ? chemin.substring(0, 250) : chemin);
                ligne.setStatutHttp(statut);
                ligne.setDateHeure(LocalDateTime.now(clock));
                ligne.setAdresseIp(adresseIp());
                repository.save(ligne);
            });
        } catch (RuntimeException e) {
            log.warn("Journal de sécurité non écrit ({}) : {}", action, e.getMessage());
        }
    }

    private static String adresseIp() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            return attributes.getRequest().getRemoteAddr();
        }
        return null;
    }
}
