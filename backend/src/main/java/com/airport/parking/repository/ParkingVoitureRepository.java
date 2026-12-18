package com.airport.parking.repository;

import com.airport.parking.entity.ParkingVoiture;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of ParkingVoiture (Spring Data generates the SQL). */
public interface ParkingVoitureRepository extends JpaRepository<ParkingVoiture, Long> {
}
