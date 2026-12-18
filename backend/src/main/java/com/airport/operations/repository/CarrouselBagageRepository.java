package com.airport.operations.repository;

import com.airport.operations.entity.CarrouselBagage;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of CarrouselBagage (Spring Data generates the SQL). */
public interface CarrouselBagageRepository extends JpaRepository<CarrouselBagage, Long> {
}
