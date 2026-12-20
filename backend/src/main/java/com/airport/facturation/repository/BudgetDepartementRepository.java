package com.airport.facturation.repository;

import com.airport.facturation.entity.BudgetDepartement;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of BudgetDepartement (Spring Data generates the SQL). */
public interface BudgetDepartementRepository extends JpaRepository<BudgetDepartement, Long> {
}
