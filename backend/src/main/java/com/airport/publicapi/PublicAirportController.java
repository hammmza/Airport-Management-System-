package com.airport.publicapi;

import com.airport.publicapi.PublicDtos.GuestBookingRequest;
import com.airport.publicapi.PublicDtos.GuestBookingResponse;
import com.airport.publicapi.PublicDtos.PublicCompagnieResponse;
import com.airport.publicapi.PublicDtos.PublicContactRequest;
import com.airport.publicapi.PublicDtos.PublicContactResponse;
import com.airport.publicapi.PublicDtos.PublicVolResponse;
import jakarta.validation.Valid;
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

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/public")
public class PublicAirportController {

    private final PublicAirportService airportService;
    private final PublicBookingService bookingService;

    public PublicAirportController(PublicAirportService airportService, PublicBookingService bookingService) {
        this.airportService = airportService;
        this.bookingService = bookingService;
    }

    @GetMapping("/vols")
    public List<PublicVolResponse> findFlights(
            @RequestParam(required = false) String direction,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String compagnie,
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return airportService.findPublicFlights(direction, q, compagnie, statut, date);
    }

    @GetMapping("/vols/{id}")
    public PublicVolResponse findFlight(@PathVariable Long id) {
        return airportService.findPublicFlight(id);
    }

    @GetMapping("/compagnies")
    public List<PublicCompagnieResponse> findAirlines() {
        return airportService.findActiveAirlines();
    }

    @PostMapping("/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    public GuestBookingResponse createGuestBooking(@Valid @RequestBody GuestBookingRequest request) {
        return bookingService.createGuestBooking(request);
    }

    @PostMapping("/contact")
    @ResponseStatus(HttpStatus.CREATED)
    public PublicContactResponse submitContact(@Valid @RequestBody PublicContactRequest request) {
        return bookingService.submitContact(request);
    }
}
