package com.airport.parking.controller;

import com.airport.common.crud.ChangementStatutRequest;
import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.common.crud.Indicateur;
import com.airport.parking.dto.LocationDto;
import com.airport.parking.dto.ParkingDto;
import com.airport.parking.dto.TransportDto;
import com.airport.parking.service.DemandeTransportService;
import com.airport.parking.service.LocationServices;
import com.airport.parking.service.NavetteServices;
import com.airport.parking.service.ParkingDashboardService;
import com.airport.parking.service.ParkingService;
import com.airport.parking.service.PlaceService;
import com.airport.parking.service.ReservationParkingService;
import com.airport.parking.service.SessionParkingService;
import com.airport.parking.service.TarifService;
import com.airport.parking.service.TransportReferentielServices;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * REST controllers of the "Parking, transports et location" module (permissions PARKING_LIRE / PARKING_GERER).
 * Each nested class is a separate Spring controller; the standard CRUD endpoints come from CrudController.
 */
public final class ParkingControllers {

    private ParkingControllers() {
    }

    /** Body of a refusal: the reason. */
    public record MotifRequest(@Size(max = 300) String commentaire) {
    }

    // ===================== car parks: /api/parking =====================

    @RestController
    @RequestMapping("/api/parking/parkings")
    public static class ParkingController
            extends CrudController<ParkingDto.ParkingRequest, ParkingDto.ParkingResponse> {
        private final ParkingService service;
        public ParkingController(ParkingService service) { this.service = service; }
        @Override protected CrudService<?, ParkingDto.ParkingRequest, ParkingDto.ParkingResponse> service() {
            return service;
        }
    }

    @RestController
    @RequestMapping("/api/parking/places")
    public static class PlaceController extends CrudController<ParkingDto.PlaceRequest, ParkingDto.PlaceResponse> {
        private final PlaceService service;
        public PlaceController(PlaceService service) { this.service = service; }
        @Override protected CrudService<?, ParkingDto.PlaceRequest, ParkingDto.PlaceResponse> service() {
            return service;
        }
    }

    @RestController
    @RequestMapping("/api/parking/tarifs")
    public static class TarifController extends CrudController<ParkingDto.TarifRequest, ParkingDto.TarifResponse> {
        private final TarifService service;
        public TarifController(TarifService service) { this.service = service; }
        @Override protected CrudService<?, ParkingDto.TarifRequest, ParkingDto.TarifResponse> service() {
            return service;
        }
    }

    @RestController
    @RequestMapping("/api/parking/reservations")
    public static class ReservationParkingController
            extends CrudController<ParkingDto.ReservationRequest, ParkingDto.ReservationResponse> {
        private final ReservationParkingService service;
        public ReservationParkingController(ReservationParkingService service) { this.service = service; }
        @Override protected CrudService<?, ParkingDto.ReservationRequest, ParkingDto.ReservationResponse> service() {
            return service;
        }

        @PostMapping("/{id}/annulation")
        public ParkingDto.ReservationResponse annuler(@PathVariable Long id) {
            return service.annuler(id);
        }
    }

    /**
     * Entries and exits:
     *   GET  /api/parking/sessions?statut=EN_COURS   GET /api/parking/sessions/{id}
     *   POST /api/parking/sessions                   entry (ticket created)
     *   POST /api/parking/sessions/{id}/sortie       exit (fee computed)
     */
    @RestController
    @RequestMapping("/api/parking")
    public static class SessionParkingController {
        private final SessionParkingService service;
        private final ParkingDashboardService dashboardService;

        public SessionParkingController(SessionParkingService service, ParkingDashboardService dashboardService) {
            this.service = service;
            this.dashboardService = dashboardService;
        }

        @GetMapping("/sessions")
        public List<ParkingDto.SessionResponse> findAll(@RequestParam Map<String, String> filters) {
            return service.findAll(filters);
        }

        @GetMapping("/sessions/{id}")
        public ParkingDto.SessionResponse findById(@PathVariable Long id) {
            return service.findById(id);
        }

        @PostMapping("/sessions")
        @ResponseStatus(HttpStatus.CREATED)
        public ParkingDto.SessionResponse entree(@Valid @RequestBody ParkingDto.EntreeRequest request) {
            return service.entree(request);
        }

        @PostMapping("/sessions/{id}/sortie")
        public ParkingDto.SessionResponse sortie(@PathVariable Long id,
                                                 @RequestBody(required = false) ParkingDto.SortieRequest request) {
            return service.sortie(id, request);
        }

        @GetMapping("/simulation")
        public ParkingDto.SimulationResponse simuler(
                @RequestParam Long parkingId,
                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime entree,
                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime sortie) {
            return service.simuler(parkingId, entree, sortie);
        }

        @GetMapping("/tableau-de-bord")
        public List<Indicateur> tableauDeBord() {
            return dashboardService.indicateurs();
        }
    }

    // ===================== ground transport: /api/transports =====================

    @RestController
    @RequestMapping("/api/transports/prestataires")
    public static class PrestataireController
            extends CrudController<TransportDto.PrestataireRequest, TransportDto.PrestataireResponse> {
        private final TransportReferentielServices.PrestataireService service;
        public PrestataireController(TransportReferentielServices.PrestataireService service) { this.service = service; }
        @Override protected CrudService<?, TransportDto.PrestataireRequest, TransportDto.PrestataireResponse> service() {
            return service;
        }
    }

    @RestController
    @RequestMapping("/api/transports/vehicules")
    public static class VehiculeTransportController
            extends CrudController<TransportDto.VehiculeRequest, TransportDto.VehiculeResponse> {
        private final TransportReferentielServices.VehiculeTransportService service;
        public VehiculeTransportController(TransportReferentielServices.VehiculeTransportService service) {
            this.service = service;
        }
        @Override protected CrudService<?, TransportDto.VehiculeRequest, TransportDto.VehiculeResponse> service() {
            return service;
        }
    }

    @RestController
    @RequestMapping("/api/transports/conducteurs")
    public static class ConducteurController
            extends CrudController<TransportDto.ConducteurRequest, TransportDto.ConducteurResponse> {
        private final TransportReferentielServices.ConducteurService service;
        public ConducteurController(TransportReferentielServices.ConducteurService service) { this.service = service; }
        @Override protected CrudService<?, TransportDto.ConducteurRequest, TransportDto.ConducteurResponse> service() {
            return service;
        }
    }

    @RestController
    @RequestMapping("/api/transports/arrets")
    public static class ArretController extends CrudController<TransportDto.ArretRequest, TransportDto.ArretResponse> {
        private final TransportReferentielServices.ArretService service;
        public ArretController(TransportReferentielServices.ArretService service) { this.service = service; }
        @Override protected CrudService<?, TransportDto.ArretRequest, TransportDto.ArretResponse> service() {
            return service;
        }
    }

    @RestController
    @RequestMapping("/api/transports/lignes")
    public static class LigneController extends CrudController<TransportDto.LigneRequest, TransportDto.LigneResponse> {
        private final TransportReferentielServices.LigneService service;
        public LigneController(TransportReferentielServices.LigneService service) { this.service = service; }
        @Override protected CrudService<?, TransportDto.LigneRequest, TransportDto.LigneResponse> service() {
            return service;
        }
    }

    @RestController
    @RequestMapping("/api/transports/arrets-lignes")
    public static class ArretLigneController
            extends CrudController<TransportDto.ArretLigneRequest, TransportDto.ArretLigneResponse> {
        private final NavetteServices.ArretLigneService service;
        public ArretLigneController(NavetteServices.ArretLigneService service) { this.service = service; }
        @Override protected CrudService<?, TransportDto.ArretLigneRequest, TransportDto.ArretLigneResponse> service() {
            return service;
        }
    }

    @RestController
    @RequestMapping("/api/transports/courses")
    public static class CourseController
            extends CrudController<TransportDto.CourseRequest, TransportDto.CourseResponse> {
        private final NavetteServices.CourseNavetteService service;
        public CourseController(NavetteServices.CourseNavetteService service) { this.service = service; }
        @Override protected CrudService<?, TransportDto.CourseRequest, TransportDto.CourseResponse> service() {
            return service;
        }

        @PostMapping("/{id}/statut")
        public TransportDto.CourseResponse changerStatut(@PathVariable Long id,
                                                         @Valid @RequestBody ChangementStatutRequest request) {
            return service.changerStatut(id, request);
        }
    }

    @RestController
    @RequestMapping("/api/transports/reservations-navette")
    public static class ReservationNavetteController
            extends CrudController<TransportDto.ReservationNavetteRequest, TransportDto.ReservationNavetteResponse> {
        private final NavetteServices.ReservationNavetteService service;
        public ReservationNavetteController(NavetteServices.ReservationNavetteService service) { this.service = service; }
        @Override
        protected CrudService<?, TransportDto.ReservationNavetteRequest, TransportDto.ReservationNavetteResponse> service() {
            return service;
        }

        @PostMapping("/{id}/annulation")
        public TransportDto.ReservationNavetteResponse annuler(@PathVariable Long id) {
            return service.annuler(id);
        }
    }

    @RestController
    @RequestMapping("/api/transports/demandes")
    public static class DemandeTransportController
            extends CrudController<TransportDto.DemandeRequest, TransportDto.DemandeResponse> {
        private final DemandeTransportService service;
        public DemandeTransportController(DemandeTransportService service) { this.service = service; }
        @Override protected CrudService<?, TransportDto.DemandeRequest, TransportDto.DemandeResponse> service() {
            return service;
        }

        @PostMapping("/{id}/acceptation")
        public TransportDto.DemandeResponse accepter(@PathVariable Long id,
                                                     @Valid @RequestBody TransportDto.AcceptationRequest request) {
            return service.accepter(id, request);
        }

        @PostMapping("/{id}/refus")
        public TransportDto.DemandeResponse refuser(@PathVariable Long id, @Valid @RequestBody MotifRequest request) {
            return service.refuser(id, request.commentaire());
        }

        @PostMapping("/{id}/fin")
        public TransportDto.DemandeResponse terminer(@PathVariable Long id) {
            return service.terminer(id);
        }
    }

    // ===================== car rental: /api/location =====================

    @RestController
    @RequestMapping("/api/location/clients")
    public static class ClientLocationController
            extends CrudController<LocationDto.ClientRequest, LocationDto.ClientResponse> {
        private final LocationServices.ClientLocationService service;
        public ClientLocationController(LocationServices.ClientLocationService service) { this.service = service; }
        @Override protected CrudService<?, LocationDto.ClientRequest, LocationDto.ClientResponse> service() {
            return service;
        }
    }

    @RestController
    @RequestMapping("/api/location/vehicules")
    public static class VehiculeLocationController
            extends CrudController<LocationDto.VehiculeRequest, LocationDto.VehiculeResponse> {
        private final LocationServices.VehiculeLocationService service;
        public VehiculeLocationController(LocationServices.VehiculeLocationService service) { this.service = service; }
        @Override protected CrudService<?, LocationDto.VehiculeRequest, LocationDto.VehiculeResponse> service() {
            return service;
        }
    }

    @RestController
    @RequestMapping("/api/location/reservations")
    public static class ReservationLocationController
            extends CrudController<LocationDto.ReservationRequest, LocationDto.ReservationResponse> {
        private final LocationServices.ReservationLocationService service;
        public ReservationLocationController(LocationServices.ReservationLocationService service) {
            this.service = service;
        }
        @Override protected CrudService<?, LocationDto.ReservationRequest, LocationDto.ReservationResponse> service() {
            return service;
        }

        @PostMapping("/{id}/statut")
        public LocationDto.ReservationResponse changerStatut(@PathVariable Long id,
                                                             @Valid @RequestBody ChangementStatutRequest request) {
            return service.changerStatut(id, request);
        }
    }
}
