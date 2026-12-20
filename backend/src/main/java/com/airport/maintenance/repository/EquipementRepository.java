package com.airport.maintenance.repository;

import com.airport.maintenance.entity.Equipement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EquipementRepository extends JpaRepository<Equipement, Long> {

    Optional<Equipement> findByCode(String code);
}
