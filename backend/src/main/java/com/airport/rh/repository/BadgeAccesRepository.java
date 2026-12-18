package com.airport.rh.repository;

import com.airport.rh.entity.BadgeAcces;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BadgeAccesRepository extends JpaRepository<BadgeAcces, Long> {

    Optional<BadgeAcces> findByNumero(String numero);

    boolean existsByEmployeIdAndStatut(Long employeId, BadgeAcces.Statut statut);
}
