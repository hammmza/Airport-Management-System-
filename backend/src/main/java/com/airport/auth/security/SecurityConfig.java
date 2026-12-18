package com.airport.auth.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Spring Security configuration.
 *
 * How a request is checked:
 *  1. Angular sends "Authorization: Bearer <token>".
 *  2. Spring checks the signature and the expiry date of the token (JwtDecoder).
 *  3. The "permissions" claim becomes the user's authorities (VOLS_GERER...),
 *     the "roles" claim becomes ROLE_ADMIN, ROLE_TECHNICIEN...
 *  4. The rules below and @PreAuthorize on the controllers decide: allowed, 401 or 403.
 *
 * No HTTP session and no cookie: each request carries its token ("stateless").
 * That is also why CSRF protection is disabled: CSRF attacks use cookies,
 * which this API does not use.
 *
 * Access rules (step 1b): each module has a URL prefix and two permissions, listed
 * in MODULE_RULES. The passenger module (student B) and GET /api/vols stay open,
 * so the existing pages keep working without login (see docs/decisions.md).
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    /** One URL prefix of a module, with its read (GET) and manage (POST/PUT/DELETE) permissions. */
    record ModuleRule(String pattern, String readPermission, String writePermission) {
    }

    /** The access table of the application: one line per module. */
    static final List<ModuleRule> MODULE_RULES = List.of(
            // Not "/api/vols/**": /api/vols/{id}/sieges and /embarquement belong to the open passenger module.
            new ModuleRule("/api/operations/**", "VOLS_LIRE", "VOLS_GERER"),
            new ModuleRule("/api/parking/**", "PARKING_LIRE", "PARKING_GERER"),
            new ModuleRule("/api/transports/**", "PARKING_LIRE", "PARKING_GERER"),
            new ModuleRule("/api/location/**", "PARKING_LIRE", "PARKING_GERER"),
            new ModuleRule("/api/facturation/**", "FACTURATION_LIRE", "FACTURATION_GERER"),
            new ModuleRule("/api/stocks/**", "STOCKS_LIRE", "STOCKS_GERER"),
            new ModuleRule("/api/fret/**", "FRET_LIRE", "FRET_GERER"),
            new ModuleRule("/api/communication/**", "COMMUNICATION_GERER", "COMMUNICATION_GERER"),
            new ModuleRule("/api/rh/**", "RH_LIRE", "RH_GERER"),
            new ModuleRule("/api/maintenance/**", "MAINTENANCE_LIRE", "MAINTENANCE_GERER"),
            new ModuleRule("/api/admin/**", "UTILISATEURS_GERER", "UTILISATEURS_GERER"));

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   JsonSecurityErrorHandler errorHandler) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> {
                    // Browser CORS "preflight" requests never carry a token.
                    auth.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll();
                    auth.requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll();
                    auth.requestMatchers("/api/auth/**").authenticated();

                    // Airport announcements are public (display screens); my notifications need a login.
                    auth.requestMatchers(HttpMethod.GET, "/api/communication/annonces/actives").permitAll();
                    auth.requestMatchers("/api/communication/mes-notifications/**").authenticated();

                    // Incidents: anyone allowed may declare one (and see the categories and his own
                    // declarations), only managers handle them.
                    auth.requestMatchers(HttpMethod.GET, "/api/incidents/categories", "/api/incidents/mes-declarations")
                            .hasAnyAuthority("INCIDENTS_DECLARER", "INCIDENTS_LIRE", "INCIDENTS_GERER");
                    auth.requestMatchers(HttpMethod.GET, "/api/incidents/**")
                            .hasAnyAuthority("INCIDENTS_LIRE", "INCIDENTS_GERER");
                    auth.requestMatchers(HttpMethod.POST, "/api/incidents", "/api/incidents/mes-declarations")
                            .hasAnyAuthority("INCIDENTS_DECLARER", "INCIDENTS_GERER");
                    auth.requestMatchers("/api/incidents/**").hasAuthority("INCIDENTS_GERER");

                    auth.requestMatchers(HttpMethod.GET, "/api/admin/journal/**").hasAuthority("JOURNAL_LIRE");

                    for (ModuleRule rule : MODULE_RULES) {
                        // Reading is allowed with the read OR the manage permission.
                        // (distinct(): some modules use the same code for both, duplicates are refused)
                        auth.requestMatchers(HttpMethod.GET, rule.pattern()).hasAnyAuthority(
                                java.util.stream.Stream.of(rule.readPermission(), rule.writePermission())
                                        .distinct().toArray(String[]::new));
                        auth.requestMatchers(rule.pattern()).hasAuthority(rule.writePermission());
                    }

                    // Public airport website endpoints (no authentication required)
                    auth.requestMatchers(HttpMethod.GET, "/api/health").permitAll();
                    auth.requestMatchers(HttpMethod.GET, "/api/public/**").permitAll();
                    auth.requestMatchers(HttpMethod.POST, "/api/public/bookings", "/api/public/contact").permitAll();
                    auth.requestMatchers(HttpMethod.GET, "/api/vols", "/api/vols/*", "/api/vols/*/sieges").permitAll();
                    auth.requestMatchers(HttpMethod.POST, "/api/espace-passager/recherche").permitAll();

                    // Authenticated Passenger Portal (strictly isolated to PASSENGER_PORTAL)
                    auth.requestMatchers("/api/passenger-portal/**").hasAuthority("PASSENGER_PORTAL");

                    // Staff CMS management
                    auth.requestMatchers("/api/cms/**").hasAuthority("CMS_GERER");

                    // Staff-only analytics & passenger operations (reject PASSENGER role)
                    auth.requestMatchers(
                            "/api/analytics/**",
                            "/api/passagers/**",
                            "/api/reservations/**",
                            "/api/billets/**",
                            "/api/bagages/**",
                            "/api/enregistrements/**",
                            "/api/points-controle/**",
                            "/api/vols/*/embarquement",
                            "/api/assistances/**",
                            "/api/reclamations/**",
                            "/api/objets-trouves/**",
                            "/api/demandes-restitution/**",
                            "/api/avis/**"
                    ).access((authentication, context) -> {
                        var a = authentication.get();
                        boolean isAuth = a != null && a.isAuthenticated()
                                && !(a instanceof org.springframework.security.authentication.AnonymousAuthenticationToken);
                        boolean isPassengerOnly = a != null && a.getAuthorities().stream()
                                .anyMatch(ga -> "ROLE_PASSENGER".equals(ga.getAuthority()));
                        return new org.springframework.security.authorization.AuthorizationDecision(isAuth && !isPassengerOnly);
                    });

                    // Deny anything else by default unless explicitly permitted above
                    auth.anyRequest().authenticated();
                })
                .oauth2ResourceServer(resourceServer -> resourceServer
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                        .authenticationEntryPoint(errorHandler)
                        .accessDeniedHandler(errorHandler))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(errorHandler)
                        .accessDeniedHandler(errorHandler));
        return http.build();
    }

    /** BCrypt: slow on purpose and salted, so a stolen hash is very hard to reverse. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecretKey jwtSecretKey(@Value("${app.jwt.secret:}") String secret) {
        return JwtKeys.fromSecret(secret);
    }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey jwtSecretKey) {
        return NimbusJwtEncoder.withSecretKey(jwtSecretKey).build();
    }

    /** Checks the signature (HS256), the expiry date and the issuer of each token. */
    @Bean
    public JwtDecoder jwtDecoder(SecretKey jwtSecretKey) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(jwtSecretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(JwtService.ISSUER));
        return decoder;
    }

    /** Converts the claims of a valid token into Spring authorities. */
    static Converter<Jwt, AbstractAuthenticationToken> jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(SecurityConfig::authoritiesFrom);
        return converter;
    }

    static Collection<GrantedAuthority> authoritiesFrom(Jwt jwt) {
        List<GrantedAuthority> authorities = new ArrayList<>();
        List<String> permissions = jwt.getClaimAsStringList(JwtService.CLAIM_PERMISSIONS);
        if (permissions != null) {
            permissions.forEach(code -> authorities.add(new SimpleGrantedAuthority(code)));
        }
        List<String> roles = jwt.getClaimAsStringList(JwtService.CLAIM_ROLES);
        if (roles != null) {
            roles.forEach(code -> authorities.add(new SimpleGrantedAuthority("ROLE_" + code)));
        }
        return authorities;
    }
}
