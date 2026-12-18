package com.airport.stocks.repository;

import com.airport.stocks.entity.LigneReceptionAchat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Access to the table of LigneReceptionAchat (Spring Data generates the SQL). */
public interface LigneReceptionAchatRepository extends JpaRepository<LigneReceptionAchat, Long> {

    List<LigneReceptionAchat> findByLigneCommandeId(Long ligneCommandeId);

    List<LigneReceptionAchat> findByReceptionId(Long receptionId);
}
