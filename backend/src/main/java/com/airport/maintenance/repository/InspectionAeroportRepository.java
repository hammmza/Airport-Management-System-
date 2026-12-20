package com.airport.maintenance.repository;

import com.airport.maintenance.entity.InspectionAeroport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InspectionAeroportRepository extends JpaRepository<InspectionAeroport, Long> {

    long countByReferenceStartingWith(String prefixe);
}
