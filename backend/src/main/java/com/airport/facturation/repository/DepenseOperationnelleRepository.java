package com.airport.facturation.repository;

import com.airport.facturation.entity.DepenseOperationnelle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Access to the table of DepenseOperationnelle (Spring Data generates the SQL). */
public interface DepenseOperationnelleRepository extends JpaRepository<DepenseOperationnelle, Long> {

    List<DepenseOperationnelle> findByLigneBudgetId(Long ligneBudgetId);
}
