package com.airport.auth.controller;

import com.airport.auth.dto.ChangementMotDePasseRequest;
import com.airport.auth.service.MonCompteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * PUT /api/auth/mon-compte/mot-de-passe -> the logged-in user changes his own password
 * (login required: every /api/auth/** route except the login needs a token).
 */
@RestController
@RequestMapping("/api/auth/mon-compte")
public class MonCompteController {

    private final MonCompteService service;

    public MonCompteController(MonCompteService service) {
        this.service = service;
    }

    @PutMapping("/mot-de-passe")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changerMotDePasse(@AuthenticationPrincipal Jwt jwt,
                                  @Valid @RequestBody ChangementMotDePasseRequest request) {
        service.changerMotDePasse(Long.valueOf(jwt.getSubject()), request);
    }
}
