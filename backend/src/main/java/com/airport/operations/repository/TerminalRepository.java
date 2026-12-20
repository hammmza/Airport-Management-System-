package com.airport.operations.repository;

import com.airport.operations.entity.Terminal;
import org.springframework.data.jpa.repository.JpaRepository;

/** Access to the table of Terminal (Spring Data generates the SQL). */
public interface TerminalRepository extends JpaRepository<Terminal, Long> {
}
