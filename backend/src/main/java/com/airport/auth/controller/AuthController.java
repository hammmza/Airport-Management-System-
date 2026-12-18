package com.airport.auth.controller;

import com.airport.auth.dto.LoginRequest;
import com.airport.auth.dto.LoginResponse;
import com.airport.auth.dto.UtilisateurConnecteResponse;
import com.airport.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * POST /api/auth/login -> email + password, answers a token (open to everyone)
 * GET  /api/auth/me    -> the user of the token sent (login required)
 *
 * There is no "logout" endpoint: the token is not stored on the server,
 * so Angular logs out by deleting its copy of the token.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    /** @AuthenticationPrincipal gives the token already checked by Spring Security. */
    @GetMapping("/me")
    public UtilisateurConnecteResponse me(@AuthenticationPrincipal Jwt jwt) {
        return authService.currentUser(Long.valueOf(jwt.getSubject()));
    }
}
