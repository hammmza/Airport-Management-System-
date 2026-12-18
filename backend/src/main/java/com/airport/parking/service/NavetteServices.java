package com.airport.parking.service;

import com.airport.common.crud.ChangementStatutRequest;
import com.airport.common.crud.CrudService;
import com.airport.common.exception.BusinessRuleException;
import com.airport.common.util.Enums;
import com.airport.common.util.Periodes;
import com.airport.common.util.Textes;
import com.airport.parking.dto.TransportDto.ArretLigneRequest;
import com.airport.parking.dto.TransportDto.ArretLigneResponse;
import com.airport.parking.dto.TransportDto.CourseRequest;
import com.airport.parking.dto.TransportDto.CourseResponse;
import com.airport.parking.dto.TransportDto.ReservationNavetteRequest;
import com.airport.parking.dto.TransportDto.ReservationNavetteResponse;
import com.airport.parking.entity.ArretLigneNavette;
import com.airport.parking.entity.ArretTransport;
import com.airport.parking.entity.ConducteurTransport;
import com.airport.parking.entity.CourseNavette;
import com.airport.parking.entity.LigneNavette;
import com.airport.parking.entity.ReservationNavette;
import com.airport.parking.entity.VehiculeTransport;
import com.airport.parking.repository.ArretLigneNavetteRepository;
import com.airport.parking.repository.ArretTransportRepository;
import com.airport.parking.repository.ConducteurTransportRepository;
import com.airport.parking.repository.CourseNavetteRepository;
import com.airport.parking.repository.LigneNavetteRepository;
import com.airport.parking.repository.ReservationNavetteRepository;
import com.airport.parking.repository.VehiculeTransportRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Shuttles: stops of a line, trips, seat bookings. */
public final class NavetteServices {

    private NavetteServices() {
    }

    /** Stops of a line (order and stop unique per line: database constraints). Filter: ?ligneId=. */
    @Service
    public static class ArretLigneService
            extends CrudService<ArretLigneNavette, ArretLigneRequest, ArretLigneResponse> {

        private final ArretLigneNavetteRepository repository;
        private final LigneNavetteRepository ligneRepository;
        private final ArretTransportRepository arretRepository;

        public ArretLigneService(ArretLigneNavetteRepository repository, LigneNavetteRepository ligneRepository,
                                 ArretTransportRepository arretRepository) {
            this.repository = repository;
            this.ligneRepository = ligneRepository;
            this.arretRepository = arretRepository;
        }

        @Override protected JpaRepository<ArretLigneNavette, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Arrêt de ligne"; }
        @Override protected ArretLigneNavette newEntity() { return new ArretLigneNavette(); }
        @Override protected Sort sort() { return Sort.by("ligne.code", "ordre"); }

        @Override
        protected List<ArretLigneNavette> search(Map<String, String> filters) {
            Long ligneId = filterLong(filters, "ligneId");
            return repository.findAll(sort()).stream()
                    .filter(a -> ligneId == null || Objects.equals(a.getLigne().getId(), ligneId))
                    .toList();
        }

        @Override
        protected void apply(ArretLigneRequest request, ArretLigneNavette entity) {
            entity.setLigne(trouver(ligneRepository, request.ligneId(), "Ligne"));
            entity.setArret(trouver(arretRepository, request.arretId(), "Arrêt"));
            entity.setOrdre(request.ordre());
            entity.setMinutesDepuisDepart(request.minutesDepuisDepart());
        }

        @Override
        protected ArretLigneResponse toResponse(ArretLigneNavette entity) {
            return ArretLigneResponse.from(entity);
        }
    }

    /**
     * Shuttle trips. Rules: the line is active; the vehicle and the driver are available, belong to the
     * same company and are not on another trip at the same time (DisponibiliteTransport).
     * Status: PLANIFIEE -> EN_COURS -> TERMINEE, or ANNULEE before TERMINEE.
     */
    @Service
    public static class CourseNavetteService extends CrudService<CourseNavette, CourseRequest, CourseResponse> {

        private final CourseNavetteRepository repository;
        private final LigneNavetteRepository ligneRepository;
        private final VehiculeTransportRepository vehiculeRepository;
        private final ConducteurTransportRepository conducteurRepository;
        private final ReservationNavetteRepository reservationRepository;
        private final DisponibiliteTransport disponibilite;

        public CourseNavetteService(CourseNavetteRepository repository, LigneNavetteRepository ligneRepository,
                                    VehiculeTransportRepository vehiculeRepository,
                                    ConducteurTransportRepository conducteurRepository,
                                    ReservationNavetteRepository reservationRepository,
                                    DisponibiliteTransport disponibilite) {
            this.repository = repository;
            this.ligneRepository = ligneRepository;
            this.vehiculeRepository = vehiculeRepository;
            this.conducteurRepository = conducteurRepository;
            this.reservationRepository = reservationRepository;
            this.disponibilite = disponibilite;
        }

        @Override protected JpaRepository<CourseNavette, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Course"; }
        @Override protected CourseNavette newEntity() { return new CourseNavette(); }
        @Override protected Sort sort() { return Sort.by("departPrevu"); }

        /** Filters: ?date=2026-11-28, ?ligneId=, ?statut=. */
        @Override
        protected List<CourseNavette> search(Map<String, String> filters) {
            String date = filter(filters, "date");
            LocalDate jour = date != null ? LocalDate.parse(date) : null;
            Long ligneId = filterLong(filters, "ligneId");
            String statut = filter(filters, "statut");
            return repository.findAll(sort()).stream()
                    .filter(c -> jour == null || c.getDepartPrevu().toLocalDate().equals(jour))
                    .filter(c -> ligneId == null || Objects.equals(c.getLigne().getId(), ligneId))
                    .filter(c -> statut == null || c.getStatut().name().equals(statut))
                    .toList();
        }

        @Override
        protected void apply(CourseRequest request, CourseNavette course) {
            if (course.getId() != null && course.getStatut() != CourseNavette.Statut.PLANIFIEE) {
                throw new BusinessRuleException("Seule une course planifiée peut être modifiée.");
            }
            Periodes.verifierOrdre(request.departPrevu(), request.arriveePrevue(), "Course");
            LigneNavette ligne = trouver(ligneRepository, request.ligneId(), "Ligne");
            if (!Boolean.TRUE.equals(ligne.getActif())) {
                throw new BusinessRuleException("La ligne " + ligne.getCode() + " est inactive.");
            }
            VehiculeTransport vehicule = trouver(vehiculeRepository, request.vehiculeId(), "Véhicule");
            ConducteurTransport conducteur = trouver(conducteurRepository, request.conducteurId(), "Conducteur");
            long reservees = course.getId() == null ? 0 : reservationRepository.placesReservees(course.getId(), -1L);
            if (vehicule.getCapacite() < reservees) {
                throw new BusinessRuleException("Ce véhicule n'a que " + vehicule.getCapacite() + " places pour "
                        + reservees + " places déjà réservées.");
            }
            disponibilite.verifier(vehicule, conducteur, request.departPrevu(), request.arriveePrevue(),
                    exclure(course.getId()), -1L);
            course.setLigne(ligne);
            course.setVehicule(vehicule);
            course.setConducteur(conducteur);
            course.setDepartPrevu(request.departPrevu());
            course.setArriveePrevue(request.arriveePrevue());
        }

        /** POST /api/transports/courses/{id}/statut */
        @Transactional
        public CourseResponse changerStatut(Long id, ChangementStatutRequest request) {
            CourseNavette course = findEntity(id);
            CourseNavette.Statut nouveau = Enums.required(CourseNavette.Statut.class, request.statut(), "Statut");
            boolean permis = switch (course.getStatut()) {
                case PLANIFIEE -> nouveau == CourseNavette.Statut.EN_COURS || nouveau == CourseNavette.Statut.ANNULEE;
                case EN_COURS -> nouveau == CourseNavette.Statut.TERMINEE || nouveau == CourseNavette.Statut.ANNULEE;
                case TERMINEE, ANNULEE -> false;
            };
            if (!permis) {
                throw new BusinessRuleException("Changement impossible : " + course.getStatut() + " → " + nouveau + ".");
            }
            course.setStatut(nouveau);
            return toResponse(course);
        }

        @Override
        protected CourseResponse toResponse(CourseNavette entity) {
            long reservees = entity.getId() == null ? 0 : reservationRepository.placesReservees(entity.getId(), -1L);
            return CourseResponse.from(entity, reservees);
        }
    }

    /**
     * Seat bookings on a trip. Rules: the trip is planned; both stops are served by its line and the
     * pick-up comes before the drop-off; the trip never has more passengers than vehicle seats.
     */
    @Service
    public static class ReservationNavetteService
            extends CrudService<ReservationNavette, ReservationNavetteRequest, ReservationNavetteResponse> {

        private final ReservationNavetteRepository repository;
        private final CourseNavetteRepository courseRepository;
        private final ArretTransportRepository arretRepository;
        private final ArretLigneNavetteRepository arretLigneRepository;

        public ReservationNavetteService(ReservationNavetteRepository repository,
                                         CourseNavetteRepository courseRepository,
                                         ArretTransportRepository arretRepository,
                                         ArretLigneNavetteRepository arretLigneRepository) {
            this.repository = repository;
            this.courseRepository = courseRepository;
            this.arretRepository = arretRepository;
            this.arretLigneRepository = arretLigneRepository;
        }

        @Override protected JpaRepository<ReservationNavette, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Réservation de navette"; }
        @Override protected ReservationNavette newEntity() { return new ReservationNavette(); }

        @Override
        protected List<ReservationNavette> search(Map<String, String> filters) {
            Long courseId = filterLong(filters, "courseId");
            return repository.findAll(Sort.by(Sort.Direction.DESC, "id")).stream()
                    .filter(r -> courseId == null || Objects.equals(r.getCourse().getId(), courseId))
                    .toList();
        }

        @Override
        protected void apply(ReservationNavetteRequest request, ReservationNavette reservation) {
            if (reservation.getId() != null && reservation.getStatut() != ReservationNavette.Statut.CONFIRMEE) {
                throw new BusinessRuleException("Une réservation annulée ne peut plus être modifiée.");
            }
            CourseNavette course = trouver(courseRepository, request.courseId(), "Course");
            if (course.getStatut() != CourseNavette.Statut.PLANIFIEE) {
                throw new BusinessRuleException("On ne peut réserver que sur une course planifiée.");
            }
            ArretTransport montee = trouver(arretRepository, request.arretMonteeId(), "Arrêt de montée");
            ArretTransport descente = trouver(arretRepository, request.arretDescenteId(), "Arrêt de descente");
            int ordreMontee = ordreSurLigne(course, montee);
            int ordreDescente = ordreSurLigne(course, descente);
            if (ordreMontee >= ordreDescente) {
                throw new BusinessRuleException("L'arrêt de montée doit être avant l'arrêt de descente.");
            }
            long dejaReservees = repository.placesReservees(course.getId(), exclure(reservation.getId()));
            int libres = (int) (course.getVehicule().getCapacite() - dejaReservees);
            if (request.nombrePlaces() > libres) {
                throw new BusinessRuleException("Plus assez de places : il en reste " + Math.max(libres, 0) + ".");
            }
            reservation.setCourse(course);
            reservation.setPassagerNom(request.passagerNom().trim());
            reservation.setPassagerEmail(Textes.nettoyer(request.passagerEmail()));
            reservation.setNombrePlaces(request.nombrePlaces());
            reservation.setArretMontee(montee);
            reservation.setArretDescente(descente);
        }

        /** POST /api/transports/reservations-navette/{id}/annulation */
        @Transactional
        public ReservationNavetteResponse annuler(Long id) {
            ReservationNavette reservation = findEntity(id);
            if (reservation.getStatut() == ReservationNavette.Statut.ANNULEE) {
                throw new BusinessRuleException("Cette réservation est déjà annulée.");
            }
            reservation.setStatut(ReservationNavette.Statut.ANNULEE);
            return toResponse(reservation);
        }

        private int ordreSurLigne(CourseNavette course, ArretTransport arret) {
            Optional<ArretLigneNavette> arretLigne = arretLigneRepository.findAll().stream()
                    .filter(a -> Objects.equals(a.getLigne().getId(), course.getLigne().getId()))
                    .filter(a -> Objects.equals(a.getArret().getId(), arret.getId()))
                    .findFirst();
            return arretLigne.map(ArretLigneNavette::getOrdre).orElseThrow(() -> new BusinessRuleException(
                    "L'arrêt " + arret.getNom() + " n'est pas desservi par la ligne " + course.getLigne().getCode() + "."));
        }

        @Override
        protected ReservationNavetteResponse toResponse(ReservationNavette entity) {
            return ReservationNavetteResponse.from(entity);
        }
    }
}
