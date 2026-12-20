package com.airport.auth.security;

import com.airport.auth.AuthTestData;
import com.airport.auth.entity.Utilisateur;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

import javax.crypto.SecretKey;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Creates real tokens with JwtService and checks them with the real JwtDecoder
 * of SecurityConfig (same beans as in the running application).
 */
class JwtTokenTest {

    private static final String SECRET = "test-secret-only-for-unit-tests-0123456789";

    private final SecurityConfig config = new SecurityConfig();
    private final SecretKey key = config.jwtSecretKey(SECRET);
    private final JwtDecoder decoder = config.jwtDecoder(key);

    private JwtService serviceAt(Instant now) {
        return new JwtService(config.jwtEncoder(key), 60, Clock.fixed(now, ZoneId.of("UTC")));
    }

    private final Utilisateur agent =
            AuthTestData.utilisateur(7L, "ops@airport.tn", "AGENT_OPERATIONS", "VOLS_LIRE", "VOLS_GERER");

    @Test
    void tokenContainsUserAndPermissionsAndBecomesAuthorities() {
        JwtService.Token token = serviceAt(Instant.now()).createToken(agent);

        Jwt jwt = decoder.decode(token.value());

        assertThat(jwt.getSubject()).isEqualTo("7");
        assertThat(jwt.getClaimAsString(JwtService.CLAIM_EMAIL)).isEqualTo("ops@airport.tn");
        assertThat(SecurityConfig.authoritiesFrom(jwt))
                .extracting(GrantedAuthority::getAuthority)
                .containsExactlyInAnyOrder("VOLS_LIRE", "VOLS_GERER", "ROLE_AGENT_OPERATIONS");
    }

    @Test
    void modifiedTokenIsRejected() {
        String token = serviceAt(Instant.now()).createToken(agent).value();
        // Change one character of the signature (last part of the token).
        char last = token.charAt(token.length() - 1);
        String tampered = token.substring(0, token.length() - 1) + (last == 'A' ? 'B' : 'A');

        assertThatThrownBy(() -> decoder.decode(tampered)).isInstanceOf(JwtException.class);
    }

    @Test
    void tokenSignedWithAnotherKeyIsRejected() {
        SecretKey otherKey = config.jwtSecretKey("another-secret-for-unit-tests-9876543210");
        JwtService otherService = new JwtService(config.jwtEncoder(otherKey), 60, Clock.systemUTC());
        String token = otherService.createToken(agent).value();

        assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void expiredTokenIsRejected() {
        // Created 2 hours ago with a validity of 60 minutes.
        String token = serviceAt(Instant.now().minusSeconds(7200)).createToken(agent).value();

        assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void tooShortSecretStopsTheStartup() {
        assertThatThrownBy(() -> JwtKeys.fromSecret("trop-court"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("JWT_SECRET");
    }

    @Test
    void missingSecretGivesATemporaryKey() {
        assertThat(JwtKeys.fromSecret("")).isNotNull();
        assertThat(JwtKeys.fromSecret(null).getEncoded()).hasSize(JwtKeys.MIN_SECRET_BYTES);
    }
}
