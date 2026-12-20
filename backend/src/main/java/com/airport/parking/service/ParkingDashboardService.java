package com.airport.parking.service;

import com.airport.common.crud.Indicateur;
import com.airport.parking.entity.CourseNavette;
import com.airport.parking.entity.DemandeTransport;
import com.airport.parking.entity.ParkingVoiture;
import com.airport.parking.entity.ReservationLocation;
import com.airport.parking.entity.ReservationParking;
import com.airport.parking.entity.SessionParking;
import com.airport.parking.repository.CourseNavetteRepository;
import com.airport.parking.repository.DemandeTransportRepository;
import com.airport.parking.repository.ParkingVoitureRepository;
import com.airport.parking.repository.ReservationLocationRepository;
import com.airport.parking.repository.ReservationParkingRepository;
import com.airport.parking.repository.SessionParkingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/** GET /api/parking/tableau-de-bord : occupation, takings of the day, transport and rental activity. */
@Service
@Transactional(readOnly = true)
public class ParkingDashboardService {

    private final ParkingVoitureRepository parkingRepository;
    private final SessionParkingRepository sessionRepository;
    private final ReservationParkingRepository reservationRepository;
    private final CourseNavetteRepository courseRepository;
    private final DemandeTransportRepository demandeRepository;
    private final ReservationLocationRepository locationRepository;
    private final Clock clock;

    public ParkingDashboardService(ParkingVoitureRepository parkingRepository,
                                   SessionParkingRepository sessionRepository,
                                   ReservationParkingRepository reservationRepository,
                                   CourseNavetteRepository courseRepository,
                                   DemandeTransportRepository demandeRepository,
                                   ReservationLocationRepository locationRepository, Clock clock) {
        this.parkingRepository = parkingRepository;
        this.sessionRepository = sessionRepository;
        this.reservationRepository = reservationRepository;
        this.courseRepository = courseRepository;
        this.demandeRepository = demandeRepository;
        this.locationRepository = locationRepository;
        this.clock = clock;
    }

    public List<Indicateur> indicateurs() {
        LocalDateTime maintenant = LocalDateTime.now(clock);
        LocalDate aujourdhui = maintenant.toLocalDate();

        int capacite = parkingRepository.findAll().stream()
                .filter(p -> Boolean.TRUE.equals(p.getActif())).mapToInt(ParkingVoiture::getCapacite).sum();
        List<SessionParking> sessions = sessionRepository.findAll();
        long dedans = sessions.stream().filter(s -> s.getStatut() == SessionParking.Statut.EN_COURS).count();
        BigDecimal recettes = sessions.stream()
                .filter(s -> s.getSortie() != null && s.getSortie().toLocalDate().equals(aujourdhui))
                .map(SessionParking::getMontant).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(3, RoundingMode.HALF_UP);
        long reservationsAVenir = reservationRepository.findAll().stream()
                .filter(r -> r.getStatut() == ReservationParking.Statut.CONFIRMEE && r.getFin().isAfter(maintenant))
                .count();
        long coursesDuJour = courseRepository.findAll().stream()
                .filter(c -> c.getDepartPrevu().toLocalDate().equals(aujourdhui)
                        && c.getStatut() != CourseNavette.Statut.ANNULEE)
                .count();
        long demandesEnAttente = demandeRepository.findAll().stream()
                .filter(d -> d.getStatut() == DemandeTransport.Statut.NOUVELLE).count();
        long locationsEnCours = locationRepository.findAll().stream()
                .filter(l -> l.getStatut() == ReservationLocation.Statut.EN_COURS).count();

        long taux = capacite == 0 ? 0 : Math.round(100.0 * dedans / capacite);
        return List.of(
                Indicateur.of("Véhicules garés", dedans, "sur " + capacite + " places (" + taux + " %)",
                        taux >= 90 ? "danger" : taux >= 70 ? "warning" : "success"),
                Indicateur.of("Recettes du jour", recettes + " DT", "sorties de parking", "info"),
                Indicateur.of("Réservations à venir", reservationsAVenir, "places réservées", "neutral"),
                Indicateur.of("Navettes du jour", coursesDuJour, "courses planifiées", "neutral"),
                Indicateur.of("Demandes de transport", demandesEnAttente, "en attente",
                        demandesEnAttente > 0 ? "warning" : "success"),
                Indicateur.of("Locations en cours", locationsEnCours, "véhicules sortis", "neutral"));
    }
}
