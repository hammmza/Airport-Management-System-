package com.airport.facturation.repository;

import com.airport.facturation.entity.ReglementFacture;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Access to the table of ReglementFacture (Spring Data generates the SQL). */
public interface ReglementFactureRepository extends JpaRepository<ReglementFacture, Long> {

    List<ReglementFacture> findByFactureId(Long factureId);

    boolean existsByReference(String reference);
}
