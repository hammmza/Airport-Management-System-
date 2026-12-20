package com.airport.facturation.repository;

import com.airport.facturation.entity.PrestationFacturable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Access to the table of PrestationFacturable (Spring Data generates the SQL). */
public interface PrestationFacturableRepository extends JpaRepository<PrestationFacturable, Long> {

    List<PrestationFacturable> findByClientIdAndStatut(Long clientId, PrestationFacturable.Statut statut);

    List<PrestationFacturable> findByFactureId(Long factureId);
}
