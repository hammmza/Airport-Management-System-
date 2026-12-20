package com.airport.auth.security;

import com.airport.auth.entity.Utilisateur;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * Creates the JWT (JSON Web Token) given to a user after a successful login.
 *
 * A JWT is a signed text: "header.claims.signature". The claims say who the user is
 * (id, email) and what they may do (permissions). The signature is computed with
 * the secret key: if anyone changes one character, the backend refuses the token.
 * The token is NOT encrypted: it must never contain a password.
 *
 * Angular stores the token and sends it in every request:
 *   Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
 */
@Service
public class JwtService {

    public static final String ISSUER = "airport-api";
    public static final String CLAIM_EMAIL = "email";
    public static final String CLAIM_ROLES = "roles";
    public static final String CLAIM_PERMISSIONS = "permissions";

    private final JwtEncoder jwtEncoder;
    private final Duration validity;
    private final Clock clock;

    public JwtService(JwtEncoder jwtEncoder,
                      @Value("${app.jwt.expiration-minutes:480}") long expirationMinutes,
                      Clock clock) {
        this.jwtEncoder = jwtEncoder;
        this.validity = Duration.ofMinutes(expirationMinutes);
        this.clock = clock;
    }

    /** The signed token and its expiry date (sent to Angular). */
    public record Token(String value, Instant expiresAt) {
    }

    public Token createToken(Utilisateur utilisateur) {
        Instant now = clock.instant();
        Instant expiresAt = now.plus(validity);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(ISSUER)
                .subject(String.valueOf(utilisateur.getId()))
                .issuedAt(now)
                .expiresAt(expiresAt)
                .claim(CLAIM_EMAIL, utilisateur.getEmail())
                .claim(CLAIM_ROLES, List.copyOf(utilisateur.getRoleCodes()))
                .claim(CLAIM_PERMISSIONS, List.copyOf(utilisateur.getPermissionCodes()))
                .build();

        // The algorithm is written explicitly: HS256 = HMAC with SHA-256 and the secret key.
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String value = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new Token(value, expiresAt);
    }
}
