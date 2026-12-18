package com.airport.stocks.repository;

import com.airport.stocks.entity.CommandeAchat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Access to the table of CommandeAchat (Spring Data generates the SQL). */
public interface CommandeAchatRepository extends JpaRepository<CommandeAchat, Long> {

    long countByNumeroStartingWith(String prefixe);

    Optional<CommandeAchat> findByNumero(String numero);
}
