package com.airport.rh.repository;

import com.airport.rh.entity.ContratEmploye;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ContratEmployeRepository extends JpaRepository<ContratEmploye, Long> {

    List<ContratEmploye> findByEmployeId(Long employeId);
}
