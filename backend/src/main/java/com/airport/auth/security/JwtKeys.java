package com.airport.auth.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

/**
 * Builds the secret key that signs and checks the tokens.
 *
 * The secret comes from the environment variable JWT_SECRET (never from a file):
 *   $env:JWT_SECRET = "a long random text of at least 32 characters"
 *
 * If JWT_SECRET is not defined, a random key is generated at startup so the
 * application still starts (the passenger pages do not need a login). The
 * drawback is written in the log: every restart logs all users out.
 */
public final class JwtKeys {

    /** HS256 needs a key of at least 256 bits = 32 bytes. */
    public static final int MIN_SECRET_BYTES = 32;

    private static final Logger log = LoggerFactory.getLogger(JwtKeys.class);

    private JwtKeys() {
    }

    public static SecretKey fromSecret(String secret) {
        if (secret == null || secret.isBlank()) {
            log.warn("JWT_SECRET n'est pas défini : une clé temporaire est générée. "
                    + "Les utilisateurs devront se reconnecter après chaque redémarrage du backend. "
                    + "Définissez $env:JWT_SECRET (32 caractères minimum) pour garder les sessions.");
            byte[] random = new byte[MIN_SECRET_BYTES];
            new SecureRandom().nextBytes(random);
            return new SecretKeySpec(random, "HmacSHA256");
        }
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < MIN_SECRET_BYTES) {
            throw new IllegalStateException("JWT_SECRET est trop court : " + bytes.length
                    + " octets, il en faut au moins " + MIN_SECRET_BYTES + ".");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }
}
