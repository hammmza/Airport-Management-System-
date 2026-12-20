package com.airport.publicapi;

import com.airport.auth.security.JsonSecurityErrorHandler;
import com.airport.auth.security.JwtService;
import com.airport.auth.security.SecurityConfig;
import com.airport.common.config.ClockConfig;
import com.airport.common.config.CorsConfig;
import com.airport.passengers.controller.PassagerController;
import com.airport.passengers.controller.ReservationController;
import com.airport.passengers.service.PassagerService;
import com.airport.passengers.service.ReservationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        PublicAirportController.class,
        PassagerController.class,
        ReservationController.class,
        AnalyticsController.class
})
@Import({SecurityConfig.class, CorsConfig.class, JsonSecurityErrorHandler.class, JwtService.class, ClockConfig.class})
class PublicSecurityAndRoutingTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PublicAirportService publicAirportService;

    @MockitoBean
    private PublicBookingService publicBookingService;

    @MockitoBean
    private PassagerService passagerService;

    @MockitoBean
    private ReservationService reservationService;

    @MockitoBean
    private com.airport.operations.repository.VolRepository volRepository;

    @MockitoBean
    private com.airport.passengers.repository.ReservationRepository reservationRepository;

    @MockitoBean
    private com.airport.passengers.repository.PassagerRepository passagerRepository;

    @MockitoBean
    private com.airport.passengers.repository.EnregistrementRepository enregistrementRepository;

    @MockitoBean
    private com.airport.passengers.repository.BagageRepository bagageRepository;

    @MockitoBean
    private com.airport.passengers.repository.DemandeAssistancePassagerRepository assistanceRepository;

    @MockitoBean
    private com.airport.passengers.repository.ReclamationRepository reclamationRepository;

    @Test
    void publicFlightsAndAirlinesAreAccessibleWithoutLogin() throws Exception {
        when(publicAirportService.findPublicFlights(any(), any(), any(), any(), any())).thenReturn(List.of());
        when(publicAirportService.findActiveAirlines()).thenReturn(List.of());

        mockMvc.perform(get("/api/public/vols")).andExpect(status().isOk());
        mockMvc.perform(get("/api/public/compagnies")).andExpect(status().isOk());
    }

    @Test
    void guestBookingIsAccessibleWithoutLogin() throws Exception {
        when(publicBookingService.createGuestBooking(any())).thenReturn(
                new PublicDtos.GuestBookingResponse(
                        "K7QZ2M",
                        "TKT1234567890",
                        "Yasmine Ben Ali",
                        "TU712",
                        "Tunisair",
                        "DJE",
                        "CDG",
                        LocalDateTime.now().plusDays(1),
                        "ECONOMIQUE",
                        new BigDecimal("420.00"),
                        "CONFIRMEE",
                        "12A",
                        true
                )
        );

        mockMvc.perform(post("/api/public/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "volId": 1,
                                  "classe": "ECONOMIQUE",
                                  "nom": "Ben Ali",
                                  "prenom": "Yasmine",
                                  "email": "yasmine@example.tn",
                                  "modePaiement": "CARTE"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reference").value("K7QZ2M"))
                .andExpect(jsonPath("$.confirmee").value(true));
    }

    @Test
    void staffPassengerEndpointsRejectAnonymousUsers() throws Exception {
        mockMvc.perform(get("/api/passagers")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/reservations")).andExpect(status().isUnauthorized());
    }

    @Test
    void staffPassengerEndpointsAllowAuthenticatedStaff() throws Exception {
        when(passagerService.findAll(any())).thenReturn(List.of());

        mockMvc.perform(get("/api/passagers").with(jwt().authorities(
                        new SimpleGrantedAuthority("PASSAGERS_GERER"))))
                .andExpect(status().isOk());
    }

    @Test
    void passengerRoleCannotAccessStaffOrAnalyticsEndpoints() throws Exception {
        mockMvc.perform(get("/api/passagers")
                        .with(jwt().authorities(
                                new SimpleGrantedAuthority("ROLE_PASSENGER"),
                                new SimpleGrantedAuthority("PASSENGER_PORTAL"))))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/analytics/overview")
                        .with(jwt().authorities(
                                new SimpleGrantedAuthority("ROLE_PASSENGER"),
                                new SimpleGrantedAuthority("PASSENGER_PORTAL"))))
                .andExpect(status().isForbidden());
    }
}
