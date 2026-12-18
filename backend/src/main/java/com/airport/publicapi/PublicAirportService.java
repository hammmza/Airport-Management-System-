package com.airport.publicapi;

import com.airport.operations.entity.AffectationPorteVol;
import com.airport.operations.entity.Vol;
import com.airport.operations.repository.AffectationPorteVolRepository;
import com.airport.operations.repository.CompagnieAerienneRepository;
import com.airport.operations.repository.VolRepository;
import com.airport.operations.service.VolService;
import com.airport.publicapi.PublicDtos.PublicCompagnieResponse;
import com.airport.publicapi.PublicDtos.PublicVolResponse;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class PublicAirportService {

    private static final String AIRPORT_CODE = "DJE";

    private final VolRepository volRepository;
    private final VolService volService;
    private final AffectationPorteVolRepository affectationPorteVolRepository;
    private final CompagnieAerienneRepository compagnieRepository;

    public PublicAirportService(VolRepository volRepository,
                                VolService volService,
                                AffectationPorteVolRepository affectationPorteVolRepository,
                                CompagnieAerienneRepository compagnieRepository) {
        this.volRepository = volRepository;
        this.volService = volService;
        this.affectationPorteVolRepository = affectationPorteVolRepository;
        this.compagnieRepository = compagnieRepository;
    }

    public List<PublicVolResponse> findPublicFlights(String direction,
                                                     String query,
                                                     String airlineCode,
                                                     String status,
                                                     LocalDate date) {
        String normalizedDirection = normalize(direction);
        String normalizedQuery = normalize(query);
        String normalizedAirline = normalize(airlineCode);
        String normalizedStatus = normalize(status);

        return volRepository.findAll(Sort.by(Sort.Direction.ASC, "dateHeureDepart")).stream()
                .map(this::toPublicVol)
                .filter(v -> normalizedDirection.isEmpty() || "ALL".equals(normalizedDirection)
                        || v.direction().equals(normalizedDirection))
                .filter(v -> normalizedAirline.isEmpty() || v.compagnieCode().equalsIgnoreCase(normalizedAirline))
                .filter(v -> normalizedStatus.isEmpty() || v.statut().equalsIgnoreCase(normalizedStatus))
                .filter(v -> date == null || v.dateHeureDepart().toLocalDate().equals(date))
                .filter(v -> normalizedQuery.isEmpty()
                        || v.numeroVol().toUpperCase(Locale.ROOT).contains(normalizedQuery)
                        || v.compagnieNom().toUpperCase(Locale.ROOT).contains(normalizedQuery)
                        || v.aeroportDepart().toUpperCase(Locale.ROOT).contains(normalizedQuery)
                        || v.aeroportArrivee().toUpperCase(Locale.ROOT).contains(normalizedQuery))
                .toList();
    }

    public PublicVolResponse findPublicFlight(Long id) {
        return toPublicVol(volService.findEntity(id));
    }

    public List<PublicCompagnieResponse> findActiveAirlines() {
        return compagnieRepository.findAll(Sort.by(Sort.Direction.ASC, "nom")).stream()
                .filter(c -> Boolean.TRUE.equals(c.getActif()))
                .map(c -> new PublicCompagnieResponse(
                        c.getId(),
                        c.getCodeIata(),
                        c.getCodeOaci(),
                        c.getNom(),
                        c.getPays()))
                .toList();
    }

    private PublicVolResponse toPublicVol(Vol vol) {
        Optional<AffectationPorteVol> gateAssignment = affectationPorteVolRepository.findFirstByVolIdOrderByDebutDesc(vol.getId());
        String gate = gateAssignment.map(a -> a.getPorte().getCode()).orElse(null);
        String terminal = gateAssignment
                .map(a -> a.getPorte().getTerminal() != null ? a.getPorte().getTerminal().getCode() : null)
                .orElse(null);

        String direction;
        if (AIRPORT_CODE.equalsIgnoreCase(vol.getAeroportDepart())) {
            direction = "DEPART";
        } else if (AIRPORT_CODE.equalsIgnoreCase(vol.getAeroportArrivee())) {
            direction = "ARRIVEE";
        } else {
            // Fallback for seeded flights before DJE-specific routes: treat outbound from TN or default as DEPART
            direction = "DEPART";
        }

        return new PublicVolResponse(
                vol.getId(),
                vol.getNumeroVol(),
                vol.getCompagnie().getCodeIata(),
                vol.getCompagnie().getNom(),
                vol.getAeroportDepart(),
                vol.getAeroportArrivee(),
                vol.getDateHeureDepart(),
                vol.getDateHeureArrivee(),
                vol.getCapacite(),
                vol.getStatut().name(),
                terminal,
                gate,
                direction
        );
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
    }
}
