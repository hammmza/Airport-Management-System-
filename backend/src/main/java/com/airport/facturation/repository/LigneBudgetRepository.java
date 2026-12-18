package com.airport.facturation.repository;

import com.airport.facturation.entity.LigneBudget;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Access to the table of LigneBudget (Spring Data generates the SQL). */
public interface LigneBudgetRepository extends JpaRepository<LigneBudget, Long> {

    List<LigneBudget> findByBudgetId(Long budgetId);
}
