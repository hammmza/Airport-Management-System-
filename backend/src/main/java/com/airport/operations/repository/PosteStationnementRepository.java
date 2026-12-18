package com.airport.operations.repository;

import com.airport.operations.entity.PosteStationnement;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of PosteStationnement (Spring Data generates the SQL). */
public interface PosteStationnementRepository extends JpaRepository<PosteStationnement, Long> {
}
