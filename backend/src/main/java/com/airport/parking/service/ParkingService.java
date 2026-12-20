package com.airport.parking.service;

import com.airport.common.crud.CrudService;
import com.airport.common.util.Enums;
import com.airport.common.util.Textes;
import com.airport.parking.dto.ParkingDto.ParkingRequest;
import com.airport.parking.dto.ParkingDto.ParkingResponse;
import com.airport.parking.entity.ParkingVoiture;
import com.airport.parking.entity.SessionParking;
import com.airport.parking.repository.ParkingVoitureRepository;
import com.airport.parking.repository.SessionParkingRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

/** Car parks, with their current occupation (vehicles inside). */
@Service
public class ParkingService extends CrudService<ParkingVoiture, ParkingRequest, ParkingResponse> {

    private final ParkingVoitureRepository repository;
    private final SessionParkingRepository sessionRepository;

    public ParkingService(ParkingVoitureRepository repository, SessionParkingRepository sessionRepository) {
        this.repository = repository;
        this.sessionRepository = sessionRepository;
    }

    @Override protected JpaRepository<ParkingVoiture, Long> repository() { return repository; }
    @Override protected String resourceName() { return "Parking"; }
    @Override protected ParkingVoiture newEntity() { return new ParkingVoiture(); }
    @Override protected Sort sort() { return Sort.by("code"); }

    @Override
    protected void apply(ParkingRequest request, ParkingVoiture entity) {
        entity.setCode(Textes.majuscules(request.code()));
        entity.setNom(request.nom().trim());
        entity.setTypeParking(Enums.required(ParkingVoiture.Type.class, request.typeParking(), "Type de parking"));
        entity.setCapacite(request.capacite());
        entity.setCouvert(Boolean.TRUE.equals(request.couvert()));
        entity.setActif(request.actif() == null || request.actif());
    }

    @Override
    protected ParkingResponse toResponse(ParkingVoiture entity) {
        long occupation = entity.getId() == null ? 0
                : sessionRepository.countByParkingIdAndStatut(entity.getId(), SessionParking.Statut.EN_COURS);
        return ParkingResponse.from(entity, occupation);
    }
}
