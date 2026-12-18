package com.airport.stocks.repository;

import com.airport.stocks.entity.Fournisseur;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of Fournisseur (Spring Data generates the SQL). */
public interface FournisseurRepository extends JpaRepository<Fournisseur, Long> {
}
