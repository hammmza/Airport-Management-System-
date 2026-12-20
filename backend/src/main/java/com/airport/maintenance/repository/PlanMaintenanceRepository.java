package com.airport.maintenance.repository;

import com.airport.maintenance.entity.PlanMaintenance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlanMaintenanceRepository extends JpaRepository<PlanMaintenance, Long> {

    List<PlanMaintenance> findByEquipementId(Long equipementId);
}
