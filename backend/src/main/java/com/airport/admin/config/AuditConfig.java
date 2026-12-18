package com.airport.admin.config;

import com.airport.admin.entity.JournalAction;
import com.airport.admin.repository.JournalActionRepository;
import com.airport.common.util.CurrentUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * Audit log (journal_action): every write request to the API (POST, PUT, PATCH, DELETE) is recorded
 * after it was handled: who, what, when, with which HTTP status. The login itself is not recorded
 * (its body contains a password; the request path alone is harmless but a failed login is not an action).
 * A failure to write the log never breaks the user's request.
 */
@Configuration
public class AuditConfig implements WebMvcConfigurer {

    private static final Logger log = LoggerFactory.getLogger(AuditConfig.class);
    private static final Set<String> ECRITURES = Set.of("POST", "PUT", "PATCH", "DELETE");

    private final ObjectProvider<JournalActionRepository> repository;
    private final ObjectProvider<Clock> clock;

    public AuditConfig(ObjectProvider<JournalActionRepository> repository, ObjectProvider<Clock> clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
                                        Exception ex) {
                enregistrer(request, response);
            }
        }).addPathPatterns("/api/**").excludePathPatterns("/api/auth/**");
    }

    private void enregistrer(HttpServletRequest request, HttpServletResponse response) {
        JournalActionRepository journal = repository.getIfAvailable();
        if (journal == null || !ECRITURES.contains(request.getMethod())) {
            return;
        }
        try {
            JournalAction ligne = new JournalAction();
            ligne.setUtilisateurEmail(CurrentUser.email());
            ligne.setMethode(request.getMethod());
            String chemin = request.getRequestURI();
            ligne.setChemin(chemin.length() > 250 ? chemin.substring(0, 250) : chemin);
            ligne.setStatutHttp(response.getStatus());
            Clock horloge = clock.getIfAvailable(Clock::systemDefaultZone);
            ligne.setDateHeure(LocalDateTime.now(horloge));
            ligne.setAdresseIp(request.getRemoteAddr());
            journal.save(ligne);
        } catch (RuntimeException e) {
            log.warn("Journal d'audit non écrit pour {} {} : {}", request.getMethod(), request.getRequestURI(),
                    e.getMessage());
        }
    }
}
