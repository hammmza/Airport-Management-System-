package com.airport.rh.repository;

import com.airport.rh.entity.Employe;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmployeRepository extends JpaRepository<Employe, Long> {

    Optional<Employe> findByUtilisateurId(Long utilisateurId);
}
