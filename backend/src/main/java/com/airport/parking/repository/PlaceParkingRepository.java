package com.airport.parking.repository;

import com.airport.parking.entity.PlaceParking;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of PlaceParking (Spring Data generates the SQL). */
public interface PlaceParkingRepository extends JpaRepository<PlaceParking, Long> {
}
