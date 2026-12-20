package com.airport.parking.repository;

import com.airport.parking.entity.DemandeTransport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DemandeTransportRepository extends JpaRepository<DemandeTransport, Long> {

    /** Accepted rides of a vehicle or of a driver (checked against the new ride's period). */
    List<DemandeTransport> findByStatutAndVehiculeId(DemandeTransport.Statut statut, Long vehiculeId);

    List<DemandeTransport> findByStatutAndConducteurId(DemandeTransport.Statut statut, Long conducteurId);
}
