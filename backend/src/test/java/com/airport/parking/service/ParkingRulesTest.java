package com.airport.parking.service;

import com.airport.common.exception.BusinessRuleException;
import com.airport.parking.dto.ParkingDto.EntreeRequest;
import com.airport.parking.dto.ParkingDto.ReservationRequest;
import com.airport.parking.dto.ParkingDto.SortieRequest;
import com.airport.parking.entity.ConducteurTransport;
import com.airport.parking.entity.ParkingVoiture;
import com.airport.parking.entity.PlaceParking;
import com.airport.parking.entity.PrestataireTransport;
import com.airport.parking.entity.ReservationParking;
import com.airport.parking.entity.SessionParking;
import com.airport.parking.entity.TarifParking;
import com.airport.parking.entity.VehiculeTransport;
import com.airport.parking.repository.CourseNavetteRepository;
import com.airport.parking.repository.DemandeTransportRepository;
import com.airport.parking.repository.ParkingVoitureRepository;
import com.airport.parking.repository.PlaceParkingRepository;
import com.airport.parking.repository.ReservationParkingRepository;
import com.airport.parking.repository.SessionParkingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

/** Parking entries/exits, space bookings and transport availability rules. */
@ExtendWith(MockitoExtension.class)
class ParkingRulesTest {

    private static final LocalDateTime MAINTENANT = LocalDateTime.of(2026, 11, 28, 10, 0);

    @Mock private SessionParkingRepository sessionRepository;
    @Mock private ParkingVoitureRepository parkingRepository;
    @Mock private PlaceParkingRepository placeRepository;
    @Mock private ReservationParkingRepository reservationRepository;
    @Mock private TarifService tarifService;
    @Mock private CourseNavetteRepository courseRepository;
    @Mock private DemandeTransportRepository demandeRepository;

    private SessionParkingService sessions;
    private ReservationParkingService reservations;
    private ParkingVoiture p1;
    private PlaceParking a01;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(MAINTENANT.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        sessions = new SessionParkingService(sessionRepository, parkingRepository, placeRepository,
                reservationRepository, tarifService, clock);
        reservations = new ReservationParkingService(reservationRepository, placeRepository, tarifService, clock);

        p1 = new ParkingVoiture();
        p1.setId(1L);
        p1.setCode("P1");
        p1.setCapacite(2);
        a01 = new PlaceParking();
        a01.setId(10L);
        a01.setNumero("A01");
        a01.setParking(p1);

        lenient().when(parkingRepository.findById(1L)).thenReturn(Optional.of(p1));
        lenient().when(placeRepository.findById(10L)).thenReturn(Optional.of(a01));
        lenient().when(sessionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(reservationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void vehicleAlreadyInsideCannotEnterAgain() {
        when(sessionRepository.existsByImmatriculationAndStatut("201 TU 1001", SessionParking.Statut.EN_COURS))
                .thenReturn(true);

        assertThatThrownBy(() -> sessions.entree(new EntreeRequest(1L, "201 tu 1001", null, null, null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("déjà dans un parking");
    }

    @Test
    void fullCarParkRefusesEntry() {
        when(sessionRepository.countByParkingIdAndStatut(1L, SessionParking.Statut.EN_COURS)).thenReturn(2L);

        assertThatThrownBy(() -> sessions.entree(new EntreeRequest(1L, "201 TU 1001", null, null, null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("complet");
    }

    @Test
    void spaceBookedBySomeoneElseCannotBeTaken() {
        ReservationParking autre = new ReservationParking();
        autre.setImmatriculation("999 TU 9999");
        when(reservationRepository.chevauchements(eq(10L), any(), any(), anyLong())).thenReturn(List.of(autre));

        assertThatThrownBy(() -> sessions.entree(new EntreeRequest(1L, "201 TU 1001", 10L, null, null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("réservée");
    }

    @Test
    void entryGivesATicketAndExitComputesTheFee() {
        var ticket = sessions.entree(new EntreeRequest(1L, "201 tu 1001", 10L, null, MAINTENANT));
        assertThat(ticket.ticket()).hasSize(8);
        assertThat(ticket.immatriculation()).isEqualTo("201 TU 1001");

        SessionParking session = new SessionParking();
        session.setId(5L);
        session.setTicket(ticket.ticket());
        session.setParking(p1);
        session.setImmatriculation("201 TU 1001");
        session.setEntree(MAINTENANT);
        when(sessionRepository.findById(5L)).thenReturn(Optional.of(session));
        TarifParking tarif = new TarifParking();
        tarif.setFranchiseMinutes(15);
        tarif.setPrixHeure(new BigDecimal("2"));
        tarif.setPlafondJour(new BigDecimal("20"));
        when(tarifService.tarifDu(1L, LocalDate.of(2026, 11, 28))).thenReturn(Optional.of(tarif));

        var sortie = sessions.sortie(5L, new SortieRequest(MAINTENANT.plusMinutes(150)));

        assertThat(sortie.montant()).isEqualByComparingTo("6");
        assertThat(sortie.statut()).isEqualTo("TERMINEE");
        assertThatThrownBy(() -> sessions.sortie(5L, new SortieRequest(null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("déjà sorti");
    }

    @Test
    void exitMustBeAfterEntry() {
        SessionParking session = new SessionParking();
        session.setParking(p1);
        session.setEntree(MAINTENANT);
        when(sessionRepository.findById(5L)).thenReturn(Optional.of(session));

        assertThatThrownBy(() -> sessions.sortie(5L, new SortieRequest(MAINTENANT.minusMinutes(1))))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("après l'entrée");
    }

    @Test
    void spaceCannotBeBookedTwiceOnOverlappingPeriods() {
        ReservationParking existante = new ReservationParking();
        existante.setDebut(MAINTENANT.plusDays(1));
        existante.setFin(MAINTENANT.plusDays(3));
        when(reservationRepository.chevauchements(eq(10L), any(), any(), eq(-1L))).thenReturn(List.of(existante));

        assertThatThrownBy(() -> reservations.create(new ReservationRequest(10L, "Client", "c@x.tn", "201 TU 1001",
                MAINTENANT.plusDays(2), MAINTENANT.plusDays(4))))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("déjà réservée");
    }

    @Test
    void bookingGetsAReferenceAndAnEstimatedPrice() {
        when(reservationRepository.chevauchements(anyLong(), any(), any(), anyLong())).thenReturn(List.of());
        when(reservationRepository.existsByReference(anyString())).thenReturn(false);
        TarifParking tarif = new TarifParking();
        tarif.setFranchiseMinutes(0);
        tarif.setPrixHeure(new BigDecimal("2"));
        tarif.setPlafondJour(new BigDecimal("20"));
        when(tarifService.tarifDu(eq(1L), any())).thenReturn(Optional.of(tarif));

        var response = reservations.create(new ReservationRequest(10L, "Client", "C@X.TN", "201 tu 1001",
                MAINTENANT.plusDays(1), MAINTENANT.plusDays(1).plusHours(3)));

        assertThat(response.reference()).startsWith("P").hasSize(8);
        assertThat(response.montantEstime()).isEqualByComparingTo("6");
        assertThat(response.clientEmail()).isEqualTo("c@x.tn");
    }

    @Test
    void bookingCannotStartInThePast() {
        assertThatThrownBy(() -> reservations.create(new ReservationRequest(10L, "Client", "c@x.tn", "201 TU 1001",
                MAINTENANT.minusDays(1), MAINTENANT.plusDays(1))))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("passé");
    }

    @Test
    void vehicleOrDriverCannotDoTwoOverlappingTrips() {
        DisponibiliteTransport disponibilite = new DisponibiliteTransport(courseRepository, demandeRepository);
        PrestataireTransport navette = new PrestataireTransport();
        navette.setId(1L);
        VehiculeTransport vehicule = new VehiculeTransport();
        vehicule.setId(3L);
        vehicule.setImmatriculation("NAV-01");
        vehicule.setPrestataire(navette);
        ConducteurTransport conducteur = new ConducteurTransport();
        conducteur.setId(4L);
        conducteur.setPrestataire(navette);
        when(courseRepository.vehiculeOccupe(eq(3L), any(), any(), anyLong())).thenReturn(true);

        assertThatThrownBy(() -> disponibilite.verifier(vehicule, conducteur, MAINTENANT, MAINTENANT.plusHours(1),
                -1L, -1L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("NAV-01");

        PrestataireTransport autre = new PrestataireTransport();
        autre.setId(2L);
        conducteur.setPrestataire(autre);
        assertThatThrownBy(() -> disponibilite.verifier(vehicule, conducteur, MAINTENANT, MAINTENANT.plusHours(1),
                -1L, -1L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("même prestataire");
    }
}
