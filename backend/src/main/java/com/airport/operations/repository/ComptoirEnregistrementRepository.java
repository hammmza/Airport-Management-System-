package com.airport.operations.repository;

import com.airport.operations.entity.ComptoirEnregistrement;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of ComptoirEnregistrement (Spring Data generates the SQL). */
public interface ComptoirEnregistrementRepository extends JpaRepository<ComptoirEnregistrement, Long> {
}
