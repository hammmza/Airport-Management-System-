package com.airport.admin;

import com.airport.admin.controller.AdminControllers;
import com.airport.admin.service.AdminServices;
import com.airport.auth.security.JsonSecurityErrorHandler;
import com.airport.auth.security.JwtService;
import com.airport.auth.security.SecurityConfig;
import com.airport.common.config.ClockConfig;
import com.airport.common.config.CorsConfig;
import com.airport.common.exception.BusinessRuleException;
import com.airport.common.exception.ForbiddenException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** The refusals of the services arrive in Angular as 409 / 403 with their French message. */
@WebMvcTest(controllers = AdminControllers.UtilisateurController.class)
@Import({SecurityConfig.class, CorsConfig.class, JsonSecurityErrorHandler.class, JwtService.class, ClockConfig.class})
class SuperAdminHttpTest {

    private static final String NOUVEAU = "test-" + "nouveau-" + 2026;

    @Autowired private MockMvc mockMvc;

    @MockitoBean private AdminServices.UtilisateurAdminService service;

    @Test
    void deletingTheSuperAdminAnswers409WithAClearMessage() throws Exception {
        doThrow(new BusinessRuleException("Le compte du super administrateur ne peut pas être supprimé."))
                .when(service).delete(10L);

        mockMvc.perform(delete("/api/admin/utilisateurs/10")
                        .with(jwt().authorities(new SimpleGrantedAuthority("UTILISATEURS_GERER"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Le compte du super administrateur ne peut pas être supprimé."));
    }

    @Test
    void anAdminDeletingAnotherAdminAnswers403WithAClearMessage() throws Exception {
        doThrow(new ForbiddenException("Seul le super administrateur peut supprimer un compte administrateur."))
                .when(service).delete(12L);

        mockMvc.perform(delete("/api/admin/utilisateurs/12")
                        .with(jwt().authorities(new SimpleGrantedAuthority("UTILISATEURS_GERER"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message")
                        .value("Seul le super administrateur peut supprimer un compte administrateur."));
    }

    @Test
    void passwordResetNeedsTheAdminPermissionAndEightCharacters() throws Exception {
        String body = "{\"nouveauMotDePasse\":\"" + NOUVEAU + "\"}";

        mockMvc.perform(post("/api/admin/utilisateurs/13/mot-de-passe").with(jwt())
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/admin/utilisateurs/13/mot-de-passe")
                        .with(jwt().authorities(new SimpleGrantedAuthority("UTILISATEURS_GERER")))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nouveauMotDePasse\":\"court\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/admin/utilisateurs/13/mot-de-passe")
                        .with(jwt().authorities(new SimpleGrantedAuthority("UTILISATEURS_GERER")))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isNoContent());
        verify(service).reinitialiserMotDePasse(eq(13L), any());
    }
}
