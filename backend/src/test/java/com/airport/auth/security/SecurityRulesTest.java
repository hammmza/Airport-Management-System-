package com.airport.auth.security;

import com.airport.auth.controller.AuthController;
import com.airport.auth.dto.LoginResponse;
import com.airport.auth.dto.UtilisateurConnecteResponse;
import com.airport.auth.service.AuthService;
import com.airport.common.config.ClockConfig;
import com.airport.common.config.CorsConfig;
import com.airport.operations.controller.VolController;
import com.airport.operations.service.VolService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Checks the HTTP security rules with the real SecurityConfig
 * (the services are replaced by mocks, no database is needed).
 */
@WebMvcTest(controllers = {AuthController.class, VolController.class})
@Import({SecurityConfig.class, CorsConfig.class, JsonSecurityErrorHandler.class, JwtService.class, ClockConfig.class})
class SecurityRulesTest {

    @Autowired private MockMvc mockMvc;

    @MockitoBean private AuthService authService;
    @MockitoBean private VolService volService;

    @Test
    void routesOutsideAuthStayOpenWithoutLogin() throws Exception {
        when(volService.findUpcoming()).thenReturn(List.of());

        mockMvc.perform(get("/api/vols")).andExpect(status().isOk());
    }

    @Test
    void loginIsOpenToEveryone() throws Exception {
        when(authService.login(any())).thenReturn(new LoginResponse("token", Instant.now(), null));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ops@airport.tn\",\"motDePasse\":\"x\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token"));
    }

    @Test
    void invalidLoginBodyGives400() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"pas-un-email\",\"motDePasse\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.motDePasse").exists());
    }

    @Test
    void meWithoutTokenGives401InTheUsualJsonFormat() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", "Bearer"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.path").value("/api/auth/me"));
    }

    @Test
    void invalidTokenGives401() throws Exception {
        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer pas.un.jeton"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void meWithValidTokenGivesTheUser() throws Exception {
        when(authService.currentUser(5L)).thenReturn(new UtilisateurConnecteResponse(
                5L, "rh@airport.tn", "Haddad", "Leila", List.of("RESPONSABLE_RH"), List.of("RH_LIRE")));

        mockMvc.perform(get("/api/auth/me").with(jwt().jwt(token -> token.subject("5"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("rh@airport.tn"));
    }

    @Test
    void passengerRoutesUnderVolsStayOpen() throws Exception {
        // /api/vols/{id}/sieges belongs to the passenger module: security must let it through
        // (404 here only because the passenger controller is not loaded in this test).
        mockMvc.perform(get("/api/vols/1/sieges")).andExpect(status().isNotFound());
    }

    @Test
    void moduleRouteWithoutTokenGives401() throws Exception {
        mockMvc.perform(get("/api/operations/terminaux")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/facturation/factures")).andExpect(status().isUnauthorized());
    }

    @Test
    void readPermissionAllowsGetButNotWrite() throws Exception {
        var lecteur = jwt().authorities(new SimpleGrantedAuthority("VOLS_LIRE"));

        // 404 = security accepted the request (no controller at this URL in this test).
        mockMvc.perform(get("/api/operations/terminaux").with(lecteur)).andExpect(status().isNotFound());
        mockMvc.perform(post("/api/operations/terminaux").with(lecteur)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void permissionOfAnotherModuleGives403() throws Exception {
        mockMvc.perform(get("/api/rh/employes")
                        .with(jwt().authorities(new SimpleGrantedAuthority("VOLS_GERER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void anyAllowedUserCanDeclareAnIncidentButNotCloseIt() throws Exception {
        var declarant = jwt().authorities(new SimpleGrantedAuthority("INCIDENTS_DECLARER"));

        mockMvc.perform(post("/api/incidents").with(declarant)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/incidents/1/statut").with(declarant)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void publicAnnouncementsNeedNoLogin() throws Exception {
        mockMvc.perform(get("/api/communication/annonces/actives")).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/communication/annonces")).andExpect(status().isUnauthorized());
    }

    @Test
    void corsPreflightFromAngularIsAccepted() throws Exception {
        mockMvc.perform(options("/api/auth/me")
                        .header("Origin", "http://localhost:4200")
                        .header("Access-Control-Request-Method", "GET")
                        .header("Access-Control-Request-Headers", "authorization"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));
    }

    @Test
    void corsFromAnotherOriginIsRefused() throws Exception {
        mockMvc.perform(options("/api/vols")
                        .header("Origin", "http://evil.example")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden());
    }
}
