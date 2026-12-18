package com.airport.communication.repository;

import com.airport.communication.entity.AnnonceAeroport;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnnonceAeroportRepository extends JpaRepository<AnnonceAeroport, Long> {
}
