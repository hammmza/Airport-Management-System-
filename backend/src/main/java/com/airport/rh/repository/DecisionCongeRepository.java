package com.airport.rh.repository;

import com.airport.rh.entity.DecisionConge;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DecisionCongeRepository extends JpaRepository<DecisionConge, Long> {

    boolean existsByDemandeId(Long demandeId);
}
