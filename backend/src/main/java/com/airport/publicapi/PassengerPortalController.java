package com.airport.publicapi;

import com.airport.auth.security.JwtService;
import com.airport.common.exception.BusinessRuleException;
import com.airport.common.exception.ResourceNotFoundException;
import com.airport.passengers.dto.AffectationSiegeRequest;
import com.airport.passengers.dto.BagageResponse;
import com.airport.passengers.dto.BilletResponse;
import com.airport.passengers.dto.EnregistrementRequest;
import com.airport.passengers.dto.PassagerResponse;
import com.airport.passengers.dto.ReclamationRequest;
import com.airport.passengers.dto.ReclamationResponse;
import com.airport.passengers.dto.ReservationDetailResponse;
import com.airport.passengers.dto.ReservationResponse;
import com.airport.passengers.entity.Billet;
import com.airport.passengers.entity.CanalEnregistrement;
import com.airport.passengers.entity.CategorieReclamation;
import com.airport.passengers.entity.Passager;
import com.airport.passengers.entity.Reservation;
import com.airport.passengers.entity.StatutReservation;
import com.airport.passengers.repository.BagageRepository;
import com.airport.passengers.repository.BilletRepository;
import com.airport.passengers.repository.EnregistrementRepository;
import com.airport.passengers.repository.PassagerRepository;
import com.airport.passengers.repository.ReclamationRepository;
import com.airport.passengers.repository.ReservationRepository;
import com.airport.passengers.service.BilletService;
import com.airport.passengers.service.ReclamationService;
import com.airport.passengers.service.ReservationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Authenticated Passenger Portal API (/api/passenger-portal/**).
 * Strictly isolated: resolves the passenger from the JWT identity and verifies
 * ownership on every reservation, ticket, bag, and complaint.
 */
@RestController
@RequestMapping("/api/passenger-portal")
@Transactional(readOnly = true)
public class PassengerPortalController {

    private final PassagerRepository passagerRepo;
    private final ReservationRepository reservationRepo;
    private final ReservationService reservationService;
    private final BilletRepository billetRepo;
    private final BilletService billetService;
    private final EnregistrementRepository enregistrementRepo;
    private final BagageRepository bagageRepo;
    private final ReclamationRepository reclamationRepo;
    private final ReclamationService reclamationService;

    public PassengerPortalController(PassagerRepository passagerRepo,
                                     ReservationRepository reservationRepo,
                                     ReservationService reservationService,
                                     BilletRepository billetRepo,
                                     BilletService billetService,
                                     EnregistrementRepository enregistrementRepo,
                                     BagageRepository bagageRepo,
                                     ReclamationRepository reclamationRepo,
                                     ReclamationService reclamationService) {
        this.passagerRepo = passagerRepo;
        this.reservationRepo = reservationRepo;
        this.reservationService = reservationService;
        this.billetRepo = billetRepo;
        this.billetService = billetService;
        this.enregistrementRepo = enregistrementRepo;
        this.bagageRepo = bagageRepo;
        this.reclamationRepo = reclamationRepo;
        this.reclamationService = reclamationService;
    }

    @GetMapping("/overview")
    public PassengerOverview overview(Authentication auth) {
        Passager pax = currentPassenger(auth);
        List<ReservationResponse> all = reservationService.findAll(null, null, pax.getId());
        LocalDateTime now = LocalDateTime.now();

        List<ReservationResponse> upcoming = all.stream()
                .filter(r -> r.statut() != StatutReservation.ANNULEE && r.dateHeureDepart().isAfter(now))
                .toList();
        List<ReservationResponse> past = all.stream()
                .filter(r -> r.dateHeureDepart().isBefore(now) || r.statut() == StatutReservation.ANNULEE)
                .toList();

        List<BagageResponse> bags = collectBags(pax.getId());
        ReservationDetailResponse nextTrip = upcoming.isEmpty()
                ? null
                : reservationService.findDetail(upcoming.get(0).id());

        return new PassengerOverview(
                PassagerResponse.from(pax),
                upcoming.size(),
                past.size(),
                bags.size(),
                nextTrip,
                upcoming,
                past
        );
    }

    @GetMapping("/bookings")
    public List<ReservationResponse> myBookings(Authentication auth) {
        Passager pax = currentPassenger(auth);
        return reservationService.findAll(null, null, pax.getId());
    }

    @GetMapping("/bookings/{id}")
    public ReservationDetailResponse myBookingDetail(@PathVariable Long id, Authentication auth) {
        Passager pax = currentPassenger(auth);
        verifyReservationOwner(id, pax.getId());
        return reservationService.findDetail(id);
    }

    @PostMapping("/bookings/{id}/cancel")
    @Transactional
    public ReservationResponse cancelMyBooking(@PathVariable Long id, Authentication auth) {
        Passager pax = currentPassenger(auth);
        verifyReservationOwner(id, pax.getId());
        return reservationService.annuler(id);
    }

    @PutMapping("/billets/{billetId}/siege")
    @Transactional
    public BilletResponse chooseMySeat(@PathVariable Long billetId,
                                       @Valid @RequestBody AffectationSiegeRequest request,
                                       Authentication auth) {
        Passager pax = currentPassenger(auth);
        verifyTicketOwner(billetId, pax.getId());
        return billetService.choisirSiege(billetId, request);
    }

    @PostMapping("/billets/{billetId}/enregistrement")
    @Transactional
    public BilletResponse onlineCheckIn(@PathVariable Long billetId, Authentication auth) {
        Passager pax = currentPassenger(auth);
        verifyTicketOwner(billetId, pax.getId());
        return billetService.enregistrer(billetId, new EnregistrementRequest(CanalEnregistrement.EN_LIGNE));
    }

    @GetMapping("/bagages")
    public List<BagageResponse> myBaggage(Authentication auth) {
        Passager pax = currentPassenger(auth);
        return collectBags(pax.getId());
    }

    @GetMapping("/reclamations")
    public List<ReclamationResponse> myComplaints(Authentication auth) {
        Passager pax = currentPassenger(auth);
        return reclamationRepo.findWithFilters(null, null).stream()
                .filter(r -> r.getPassager().getId().equals(pax.getId()))
                .map(ReclamationResponse::from)
                .toList();
    }

    @PostMapping("/reclamations")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public ReclamationResponse createMyComplaint(@Valid @RequestBody PassengerComplaintRequest req,
                                                 Authentication auth) {
        Passager pax = currentPassenger(auth);
        if (req.reservationId() != null) {
            verifyReservationOwner(req.reservationId(), pax.getId());
        }
        return reclamationService.create(new ReclamationRequest(
                pax.getId(),
                req.reservationId(),
                req.bagageId(),
                req.categorie(),
                req.sujet(),
                req.description()
        ));
    }

    private Passager currentPassenger(Authentication auth) {
        if (auth == null || auth.getName() == null) {
            throw new AccessDeniedException("Authentification requise");
        }
        String email = auth.getName();
        if (auth.getPrincipal() instanceof Jwt jwt) {
            String claimEmail = jwt.getClaimAsString(JwtService.CLAIM_EMAIL);
            if (claimEmail != null && !claimEmail.isBlank()) {
                email = claimEmail;
            }
        }
        return passagerRepo.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new BusinessRuleException("Aucun profil passager associé à ce compte"));
    }

    private void verifyReservationOwner(Long reservationId, Long passagerId) {
        Reservation reservation = reservationRepo.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation", reservationId));
        if (!reservation.getPassager().getId().equals(passagerId)) {
            throw new AccessDeniedException("Accès refusé à cette réservation");
        }
    }

    private void verifyTicketOwner(Long billetId, Long passagerId) {
        Billet billet = billetRepo.findById(billetId)
                .orElseThrow(() -> new ResourceNotFoundException("Billet", billetId));
        if (!billet.getReservation().getPassager().getId().equals(passagerId)) {
            throw new AccessDeniedException("Accès refusé à ce billet");
        }
    }

    private List<BagageResponse> collectBags(Long passagerId) {
        List<BagageResponse> result = new ArrayList<>();
        for (ReservationResponse res : reservationService.findAll(null, null, passagerId)) {
            billetRepo.findByReservationId(res.id()).ifPresent(billet ->
                    enregistrementRepo.findByBilletId(billet.getId()).ifPresent(enr ->
                            bagageRepo.findByEnregistrementIdOrderByIdAsc(enr.getId())
                                    .forEach(b -> result.add(BagageResponse.from(b)))));
        }
        return result;
    }

    public record PassengerOverview(
            PassagerResponse passager,
            int upcomingCount,
            int pastCount,
            int baggageCount,
            ReservationDetailResponse nextTrip,
            List<ReservationResponse> upcoming,
            List<ReservationResponse> past
    ) {
    }

    public record PassengerComplaintRequest(
            Long reservationId,
            Long bagageId,
            @NotNull CategorieReclamation categorie,
            @NotBlank @Size(max = 150) String sujet,
            @NotBlank @Size(max = 2000) String description
    ) {
    }
}
