package com.airport.maintenance.repository;

import com.airport.maintenance.entity.Incident;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IncidentRepository extends JpaRepository<Incident, Long> {

    long countByReferenceStartingWith(String prefixe);

    List<Incident> findByDeclareParOrderByDateDeclarationDesc(String declarePar);
}
