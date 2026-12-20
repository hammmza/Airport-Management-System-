package com.airport.facturation.repository;

import com.airport.facturation.entity.LigneFacture;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Access to the table of LigneFacture (Spring Data generates the SQL). */
public interface LigneFactureRepository extends JpaRepository<LigneFacture, Long> {

    List<LigneFacture> findByFactureId(Long factureId);
}
