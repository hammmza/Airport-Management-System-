package com.airport.parking.service;

import com.airport.common.crud.CrudService;
import com.airport.common.exception.BusinessRuleException;
import com.airport.parking.dto.ParkingDto.TarifRequest;
import com.airport.parking.dto.ParkingDto.TarifResponse;
import com.airport.parking.entity.ParkingVoiture;
import com.airport.parking.entity.TarifParking;
import com.airport.parking.repository.ParkingVoitureRepository;
import com.airport.parking.repository.TarifParkingRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.Objects;
import java.util.Optional;

/**
 * Car-park rates. Rules: the daily cap is at least the hourly price; two rates of the same
 * car park never have overlapping validity periods (so one date = one rate).
 */
@Service
public class TarifService extends CrudService<TarifParking, TarifRequest, TarifResponse> {

    private final TarifParkingRepository repository;
    private final ParkingVoitureRepository parkingRepository;

    public TarifService(TarifParkingRepository repository, ParkingVoitureRepository parkingRepository) {
        this.repository = repository;
        this.parkingRepository = parkingRepository;
    }

    @Override protected JpaRepository<TarifParking, Long> repository() { return repository; }
    @Override protected String resourceName() { return "Tarif"; }
    @Override protected TarifParking newEntity() { return new TarifParking(); }
    @Override protected Sort sort() { return Sort.by("parking.code", "dateDebut"); }

    @Override
    protected void apply(TarifRequest request, TarifParking tarif) {
        if (request.dateFin() != null && request.dateFin().isBefore(request.dateDebut())) {
            throw new BusinessRuleException("La date de fin du tarif est avant sa date de début.");
        }
        if (request.plafondJour().compareTo(request.prixHeure()) < 0) {
            throw new BusinessRuleException("Le plafond journalier doit être au moins égal au prix d'une heure.");
        }
        ParkingVoiture parking = trouver(parkingRepository, request.parkingId(), "Parking");
        LocalDate finDemandee = request.dateFin() != null ? request.dateFin() : LocalDate.MAX;
        boolean chevauche = repository.findAll().stream()
                .filter(t -> Objects.equals(t.getParking().getId(), parking.getId()))
                .filter(t -> !Objects.equals(t.getId(), tarif.getId()))
                .anyMatch(t -> {
                    LocalDate fin = t.getDateFin() != null ? t.getDateFin() : LocalDate.MAX;
                    return !t.getDateDebut().isAfter(finDemandee) && !request.dateDebut().isAfter(fin);
                });
        if (chevauche) {
            throw new BusinessRuleException("Ce parking a déjà un tarif sur cette période.");
        }
        tarif.setParking(parking);
        tarif.setLibelle(request.libelle().trim());
        tarif.setFranchiseMinutes(request.franchiseMinutes());
        tarif.setPrixHeure(request.prixHeure());
        tarif.setPlafondJour(request.plafondJour());
        tarif.setDateDebut(request.dateDebut());
        tarif.setDateFin(request.dateFin());
    }

    /** The rate of a car park valid on a given day (the most recent one if several). */
    public Optional<TarifParking> tarifDu(Long parkingId, LocalDate jour) {
        return repository.findAll().stream()
                .filter(t -> Objects.equals(t.getParking().getId(), parkingId))
                .filter(t -> t.estValideLe(jour))
                .max(Comparator.comparing(TarifParking::getDateDebut));
    }

    @Override
    protected TarifResponse toResponse(TarifParking entity) {
        return TarifResponse.from(entity);
    }
}
