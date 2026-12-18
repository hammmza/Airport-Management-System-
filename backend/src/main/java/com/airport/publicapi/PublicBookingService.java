package com.airport.publicapi;

import com.airport.common.exception.BusinessRuleException;
import com.airport.common.util.CodeGenerator;
import com.airport.operations.entity.Vol;
import com.airport.operations.service.VolService;
import com.airport.passengers.dto.AffectationSiegeRequest;
import com.airport.passengers.dto.BilletResponse;
import com.airport.passengers.dto.PaiementRequest;
import com.airport.passengers.dto.ReservationRequest;
import com.airport.passengers.dto.ReservationResponse;
import com.airport.passengers.entity.Billet;
import com.airport.passengers.entity.Passager;
import com.airport.passengers.repository.BilletRepository;
import com.airport.passengers.repository.PassagerRepository;
import com.airport.passengers.service.BilletService;
import com.airport.passengers.service.ReservationService;
import com.airport.publicapi.PublicDtos.GuestBookingRequest;
import com.airport.publicapi.PublicDtos.GuestBookingResponse;
import com.airport.publicapi.PublicDtos.PublicContactRequest;
import com.airport.publicapi.PublicDtos.PublicContactResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PublicBookingService {

    private final PassagerRepository passagerRepository;
    private final ReservationService reservationService;
    private final BilletRepository billetRepository;
    private final BilletService billetService;
    private final VolService volService;

    private record CachedBooking(GuestBookingRequest request, GuestBookingResponse response) {}
    private final Map<String, CachedBooking> idempotencyCache = new ConcurrentHashMap<>();

    public PublicBookingService(PassagerRepository passagerRepository,
                                ReservationService reservationService,
                                BilletRepository billetRepository,
                                BilletService billetService,
                                VolService volService) {
        this.passagerRepository = passagerRepository;
        this.reservationService = reservationService;
        this.billetRepository = billetRepository;
        this.billetService = billetService;
        this.volService = volService;
    }

    @Transactional
    public synchronized GuestBookingResponse createGuestBooking(GuestBookingRequest request) {
        String key = normalizeKey(request.idempotencyKey());
        CachedBooking cached = key == null ? null : idempotencyCache.get(key);
        if (cached != null) {
            if (!cached.request().equals(request)) {
                throw new BusinessRuleException("Cette clé de réservation est déjà utilisée pour une autre demande");
            }
            return cached.response();
        }

        String email = request.email().trim().toLowerCase();
        String passport = blankToNull(request.numeroPasseport());

        Passager passager = passagerRepository.findByEmailIgnoreCase(email)
                .orElseGet(() -> createNewPassenger(request, email, passport));

        ReservationResponse reservation = reservationService.create(
                new ReservationRequest(passager.getId(), request.volId(), request.classe()));

        // Simulated DEMO payment only: never processes real card data.
        reservationService.payer(reservation.id(), new PaiementRequest(request.modePaiement(), false));

        Billet billet = billetRepository.findByReservationId(reservation.id())
                .orElseThrow(() -> new BusinessRuleException("Le billet de démonstration n'a pas pu être émis"));

        String assignedSeat = null;
        if (request.siegeId() != null) {
            BilletResponse billetWithSeat = billetService.choisirSiege(
                    billet.getId(), new AffectationSiegeRequest(request.siegeId()));
            assignedSeat = billetWithSeat.siegeNumero();
        }

        Vol vol = volService.findEntity(request.volId());
        GuestBookingResponse response = new GuestBookingResponse(
                reservation.reference(),
                billet.getNumeroBillet(),
                passager.getPrenom() + " " + passager.getNom(),
                vol.getNumeroVol(),
                vol.getCompagnie().getNom(),
                vol.getAeroportDepart(),
                vol.getAeroportArrivee(),
                vol.getDateHeureDepart(),
                request.classe().name(),
                reservation.montant(),
                "CONFIRMEE",
                assignedSeat,
                true
        );

        if (key != null) {
            if (idempotencyCache.size() > 500) {
                idempotencyCache.clear();
            }
            idempotencyCache.put(key, new CachedBooking(request, response));
        }
        return response;
    }

    public PublicContactResponse submitContact(PublicContactRequest request) {
        String ref = "DJE-" + CodeGenerator.alphanumeric(6);
        return new PublicContactResponse(
                ref,
                "RECEIVED",
                "Votre demande a bien été enregistrée sous la référence " + ref + "."
        );
    }

    private Passager createNewPassenger(GuestBookingRequest request, String email, String passport) {
        if (passport != null && passagerRepository.existsByNumeroPasseport(passport)) {
            throw new BusinessRuleException("Un passager utilise déjà ce numéro de passeport");
        }
        Passager passager = new Passager();
        passager.setNom(request.nom().trim());
        passager.setPrenom(request.prenom().trim());
        passager.setEmail(email);
        passager.setTelephone(blankToNull(request.telephone()));
        passager.setDateNaissance(request.dateNaissance());
        passager.setNationalite(blankToNull(request.nationalite()));
        passager.setNumeroPasseport(passport);
        return passagerRepository.save(passager);
    }

    private static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private static String normalizeKey(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
