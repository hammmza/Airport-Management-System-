package com.airport.auth.service;

import com.airport.auth.AuthTestData;
import com.airport.auth.dto.LoginRequest;
import com.airport.auth.dto.LoginResponse;
import com.airport.auth.entity.Utilisateur;
import com.airport.auth.repository.UtilisateurRepository;
import com.airport.auth.security.JwtService;
import com.airport.auth.security.SecurityConfig;
import com.airport.common.exception.UnauthorizedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import javax.crypto.SecretKey;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final Instant MAINTENANT = Instant.parse("2026-11-27T10:00:00Z");
    /** Test value only, built at runtime: no real password is written in the code. */
    private static final String MOT_DE_PASSE = "test-" + "mdp-" + 2026;

    @Mock private UtilisateurRepository utilisateurRepository;

    /** Cost 4 = fast BCrypt for tests (the application uses the default cost 10). */
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);
    private final Clock clock = Clock.fixed(MAINTENANT, ZoneId.of("UTC"));

    private AuthService authService;
    private Utilisateur agent;

    @BeforeEach
    void setUp() {
        SecurityConfig config = new SecurityConfig();
        SecretKey key = config.jwtSecretKey("test-secret-only-for-unit-tests-0123456789");
        JwtService jwtService = new JwtService(config.jwtEncoder(key), 480, clock);
        authService = new AuthService(utilisateurRepository, passwordEncoder, jwtService, clock);

        agent = AuthTestData.utilisateur(3L, "ops@airport.tn", "AGENT_OPERATIONS", "VOLS_GERER");
        agent.setMotDePasseHash(passwordEncoder.encode(MOT_DE_PASSE));
    }

    @Test
    void correctPasswordGivesATokenAndTheUserPermissions() {
        when(utilisateurRepository.findWithPermissionsByEmailIgnoreCase("ops@airport.tn"))
                .thenReturn(Optional.of(agent));

        LoginResponse response = authService.login(new LoginRequest(" ops@airport.tn ", MOT_DE_PASSE));

        assertThat(response.token()).isNotBlank();
        assertThat(response.expireLe()).isEqualTo(MAINTENANT.plusSeconds(480 * 60));
        assertThat(response.utilisateur().permissions()).containsExactly("VOLS_GERER");
        assertThat(response.utilisateur().roles()).containsExactly("AGENT_OPERATIONS");
        assertThat(agent.getDerniereConnexion()).isEqualTo(LocalDateTime.of(2026, 11, 27, 10, 0));
    }

    @Test
    void wrongPasswordIsRefused() {
        when(utilisateurRepository.findWithPermissionsByEmailIgnoreCase(anyString()))
                .thenReturn(Optional.of(agent));

        assertThatThrownBy(() -> authService.login(new LoginRequest("ops@airport.tn", "mauvais-mdp")))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage(AuthService.MESSAGE_IDENTIFIANTS_INVALIDES);
        assertThat(agent.getDerniereConnexion()).isNull();
    }

    @Test
    void unknownEmailGivesTheSameMessageAsAWrongPassword() {
        when(utilisateurRepository.findWithPermissionsByEmailIgnoreCase(anyString()))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("inconnu@airport.tn", MOT_DE_PASSE)))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage(AuthService.MESSAGE_IDENTIFIANTS_INVALIDES);
    }

    @Test
    void accountWithoutPasswordCannotLogIn() {
        agent.setMotDePasseHash(null);
        when(utilisateurRepository.findWithPermissionsByEmailIgnoreCase(anyString()))
                .thenReturn(Optional.of(agent));

        assertThatThrownBy(() -> authService.login(new LoginRequest("ops@airport.tn", MOT_DE_PASSE)))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage(AuthService.MESSAGE_IDENTIFIANTS_INVALIDES);
    }

    @Test
    void disabledAccountCannotLogIn() {
        agent.setActif(false);
        when(utilisateurRepository.findWithPermissionsByEmailIgnoreCase(anyString()))
                .thenReturn(Optional.of(agent));

        assertThatThrownBy(() -> authService.login(new LoginRequest("ops@airport.tn", MOT_DE_PASSE)))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage(AuthService.MESSAGE_COMPTE_DESACTIVE);
    }

    @Test
    void currentUserRefusesADisabledAccount() {
        agent.setActif(false);
        when(utilisateurRepository.findWithPermissionsById(3L)).thenReturn(Optional.of(agent));

        assertThatThrownBy(() -> authService.currentUser(3L)).isInstanceOf(UnauthorizedException.class);
    }
}
