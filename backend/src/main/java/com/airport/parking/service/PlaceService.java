package com.airport.parking.service;

import com.airport.common.crud.CrudService;
import com.airport.common.util.Enums;
import com.airport.common.util.Textes;
import com.airport.parking.dto.ParkingDto.PlaceRequest;
import com.airport.parking.dto.ParkingDto.PlaceResponse;
import com.airport.parking.entity.PlaceParking;
import com.airport.parking.repository.ParkingVoitureRepository;
import com.airport.parking.repository.PlaceParkingRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Numbered spaces. The number is unique inside a car park (database constraint). Filter: ?parkingId=. */
@Service
public class PlaceService extends CrudService<PlaceParking, PlaceRequest, PlaceResponse> {

    private final PlaceParkingRepository repository;
    private final ParkingVoitureRepository parkingRepository;

    public PlaceService(PlaceParkingRepository repository, ParkingVoitureRepository parkingRepository) {
        this.repository = repository;
        this.parkingRepository = parkingRepository;
    }

    @Override protected JpaRepository<PlaceParking, Long> repository() { return repository; }
    @Override protected String resourceName() { return "Place"; }
    @Override protected PlaceParking newEntity() { return new PlaceParking(); }
    @Override protected Sort sort() { return Sort.by("parking.code", "numero"); }

    @Override
    protected List<PlaceParking> search(Map<String, String> filters) {
        Long parkingId = filterLong(filters, "parkingId");
        return repository.findAll(sort()).stream()
                .filter(p -> parkingId == null || Objects.equals(p.getParking().getId(), parkingId))
                .toList();
    }

    @Override
    protected void apply(PlaceRequest request, PlaceParking entity) {
        entity.setParking(trouver(parkingRepository, request.parkingId(), "Parking"));
        entity.setNumero(Textes.majuscules(request.numero()));
        PlaceParking.Type type = Enums.parse(PlaceParking.Type.class, request.typePlace(), "Type de place");
        entity.setTypePlace(type != null ? type : PlaceParking.Type.STANDARD);
        entity.setActive(request.active() == null || request.active());
    }

    @Override
    protected PlaceResponse toResponse(PlaceParking entity) {
        return PlaceResponse.from(entity);
    }
}
