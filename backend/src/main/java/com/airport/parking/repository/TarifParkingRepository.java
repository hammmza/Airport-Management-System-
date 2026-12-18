package com.airport.parking.repository;

import com.airport.parking.entity.TarifParking;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of TarifParking (Spring Data generates the SQL). */
public interface TarifParkingRepository extends JpaRepository<TarifParking, Long> {
}
