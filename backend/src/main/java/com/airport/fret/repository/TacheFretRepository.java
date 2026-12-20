package com.airport.fret.repository;

import com.airport.fret.entity.TacheFret;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TacheFretRepository extends JpaRepository<TacheFret, Long> {

    List<TacheFret> findByExpeditionId(Long expeditionId);
}
