package com.airport.stocks.repository;

import com.airport.stocks.entity.ReceptionAchat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Access to the table of ReceptionAchat (Spring Data generates the SQL). */
public interface ReceptionAchatRepository extends JpaRepository<ReceptionAchat, Long> {

    List<ReceptionAchat> findByCommandeId(Long commandeId);

    long countByNumeroStartingWith(String prefixe);
}
