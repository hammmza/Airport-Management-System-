package com.airport.maintenance.repository;

import com.airport.maintenance.entity.ActionIncident;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ActionIncidentRepository extends JpaRepository<ActionIncident, Long> {

    List<ActionIncident> findByIncidentIdOrderByDateActionAscIdAsc(Long incidentId);
}
