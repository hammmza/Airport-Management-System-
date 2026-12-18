package com.airport.fret.repository;

import com.airport.fret.entity.HistoriqueFret;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistoriqueFretRepository extends JpaRepository<HistoriqueFret, Long> {

    List<HistoriqueFret> findByExpeditionIdOrderByDateHeureDesc(Long expeditionId);
}
