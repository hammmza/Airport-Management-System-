package com.airport.stocks.repository;

import com.airport.stocks.entity.LigneCommandeAchat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/** Access to the table of LigneCommandeAchat (Spring Data generates the SQL). */
public interface LigneCommandeAchatRepository extends JpaRepository<LigneCommandeAchat, Long> {

    List<LigneCommandeAchat> findByCommandeId(Long commandeId);

    boolean existsByCommandeIdAndArticleId(Long commandeId, Long articleId);

    Optional<LigneCommandeAchat> findFirstByCommandeIdAndArticleId(Long commandeId, Long articleId);
}
