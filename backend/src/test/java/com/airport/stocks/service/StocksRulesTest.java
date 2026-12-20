package com.airport.stocks.service;

import com.airport.common.exception.BusinessRuleException;
import com.airport.stocks.dto.StocksDto.MouvementRequest;
import com.airport.stocks.entity.ArticleStock;
import com.airport.stocks.entity.CommandeAchat;
import com.airport.stocks.entity.Entrepot;
import com.airport.stocks.entity.Fournisseur;
import com.airport.stocks.entity.LigneCommandeAchat;
import com.airport.stocks.entity.MouvementStock;
import com.airport.stocks.entity.StockEntrepot;
import com.airport.stocks.repository.ArticleStockRepository;
import com.airport.stocks.repository.CommandeAchatRepository;
import com.airport.stocks.repository.EntrepotRepository;
import com.airport.stocks.repository.LigneCommandeAchatRepository;
import com.airport.stocks.repository.LigneReceptionAchatRepository;
import com.airport.stocks.repository.MouvementStockRepository;
import com.airport.stocks.repository.ReceptionAchatRepository;
import com.airport.stocks.repository.StockEntrepotRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Stock comes only from recorded movements; receptions are capped by what remains to receive. */
@ExtendWith(MockitoExtension.class)
class StocksRulesTest {

    @Mock private MouvementStockRepository mouvementRepository;
    @Mock private StockEntrepotRepository stockRepository;
    @Mock private ArticleStockRepository articleRepository;
    @Mock private EntrepotRepository entrepotRepository;
    @Mock private ReceptionAchatRepository receptionRepository;
    @Mock private LigneReceptionAchatRepository ligneReceptionRepository;
    @Mock private CommandeAchatRepository commandeRepository;
    @Mock private LigneCommandeAchatRepository ligneCommandeRepository;

    private MouvementStockService mouvements;
    private AchatServices.ReceptionService receptions;
    private ArticleStock lampe;
    private Entrepot atelier;
    private StockEntrepot stock;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-11-28T10:00:00Z"), ZoneOffset.UTC);
        mouvements = new MouvementStockService(mouvementRepository, stockRepository, articleRepository,
                entrepotRepository, clock);
        receptions = new AchatServices.ReceptionService(receptionRepository, ligneReceptionRepository,
                commandeRepository, ligneCommandeRepository, mouvements, clock);

        lampe = new ArticleStock();
        lampe.setId(1L);
        lampe.setReference("LAMP-01");
        lampe.setPrixUnitaireMoyen(new BigDecimal("40"));
        atelier = new Entrepot();
        atelier.setId(2L);
        atelier.setCode("ATL");
        stock = new StockEntrepot();
        stock.setArticle(lampe);
        stock.setEntrepot(atelier);
        stock.setQuantite(new BigDecimal("10"));

        lenient().when(articleRepository.findById(1L)).thenReturn(Optional.of(lampe));
        lenient().when(entrepotRepository.findById(2L)).thenReturn(Optional.of(atelier));
        lenient().when(stockRepository.findByArticleIdAndEntrepotId(1L, 2L)).thenReturn(Optional.of(stock));
        lenient().when(stockRepository.findByArticleId(1L)).thenReturn(List.of(stock));
        lenient().when(mouvementRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(receptionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    private CommandeAchat commande(CommandeAchat.Statut statut) {
        CommandeAchat commande = new CommandeAchat();
        commande.setId(5L);
        commande.setNumero("CA-2026-00005");
        commande.setEntrepot(atelier);
        commande.setStatut(statut);
        Fournisseur fournisseur = new Fournisseur();
        fournisseur.setRaisonSociale("Électro Aéro");
        commande.setFournisseur(fournisseur);
        return commande;
    }

    private LigneCommandeAchat ligne(CommandeAchat commande, String commandee, String recue) {
        LigneCommandeAchat ligne = new LigneCommandeAchat();
        ligne.setId(9L);
        ligne.setCommande(commande);
        ligne.setArticle(lampe);
        ligne.setQuantiteCommandee(new BigDecimal(commandee));
        ligne.setQuantiteRecue(new BigDecimal(recue));
        ligne.setPrixUnitaire(new BigDecimal("50"));
        return ligne;
    }

    @Test
    void stockNeverGoesBelowZero() {
        assertThatThrownBy(() -> mouvements.enregistrer(
                new MouvementRequest(1L, 2L, "SORTIE", new BigDecimal("11"), null, "Test")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Stock insuffisant");
        assertThat(stock.getQuantite()).isEqualByComparingTo("10");
    }

    @Test
    void exitIsRecordedAsANegativeMovement() {
        mouvements.enregistrer(new MouvementRequest(1L, 2L, "SORTIE", new BigDecimal("4"), null, "Balisage"));

        assertThat(stock.getQuantite()).isEqualByComparingTo("6");
        ArgumentCaptor<MouvementStock> captor = ArgumentCaptor.forClass(MouvementStock.class);
        verify(mouvementRepository).save(captor.capture());
        assertThat(captor.getValue().getQuantite()).isEqualByComparingTo("-4");
    }

    @Test
    void inventoryRecordsTheDifferenceOnly() {
        mouvements.enregistrer(new MouvementRequest(1L, 2L, "INVENTAIRE", new BigDecimal("7"), null, null));

        assertThat(stock.getQuantite()).isEqualByComparingTo("7");
        ArgumentCaptor<MouvementStock> captor = ArgumentCaptor.forClass(MouvementStock.class);
        verify(mouvementRepository).save(captor.capture());
        assertThat(captor.getValue().getQuantite()).isEqualByComparingTo("-3");
    }

    @Test
    void stockCannotBeAddedByHandOnlyByReceptions() {
        assertThatThrownBy(() -> mouvements.enregistrer(
                new MouvementRequest(1L, 2L, "RECEPTION", new BigDecimal("5"), null, null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("réception");
    }

    @Test
    void partialReceptionAddsTheReceivedQuantityAndMarksTheOrder() {
        CommandeAchat commande = commande(CommandeAchat.Statut.ENVOYEE);
        LigneCommandeAchat ligne = ligne(commande, "30", "0");
        when(ligneCommandeRepository.findById(9L)).thenReturn(Optional.of(ligne));
        when(ligneCommandeRepository.findByCommandeId(5L)).thenReturn(List.of(ligne));

        receptions.recevoirLigne(9L, new BigDecimal("10"), "BL-1", null);

        assertThat(stock.getQuantite()).isEqualByComparingTo("20");
        assertThat(ligne.getQuantiteRecue()).isEqualByComparingTo("10");
        assertThat(commande.getStatut()).isEqualTo(CommandeAchat.Statut.PARTIELLEMENT_RECUE);
        // weighted average: (10 x 40 + 10 x 50) / 20 = 45
        assertThat(lampe.getPrixUnitaireMoyen()).isEqualByComparingTo("45");
    }

    @Test
    void cannotReceiveMoreThanWhatRemains() {
        CommandeAchat commande = commande(CommandeAchat.Statut.PARTIELLEMENT_RECUE);
        LigneCommandeAchat ligne = ligne(commande, "30", "25");
        when(ligneCommandeRepository.findById(9L)).thenReturn(Optional.of(ligne));

        assertThatThrownBy(() -> receptions.recevoirLigne(9L, new BigDecimal("6"), null, null))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("il reste 5");
        assertThat(stock.getQuantite()).isEqualByComparingTo("10");
    }

    @Test
    void draftOrderCannotBeReceivedSoItNeverChangesTheStock() {
        CommandeAchat commande = commande(CommandeAchat.Statut.BROUILLON);
        when(ligneCommandeRepository.findById(9L)).thenReturn(Optional.of(ligne(commande, "30", "0")));

        assertThatThrownBy(() -> receptions.recevoirLigne(9L, new BigDecimal("5"), null, null))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("envoyée");
        verify(stockRepository, never()).save(any());
    }

    @Test
    void completeReceptionReceivesWhatRemainsAndClosesTheOrder() {
        CommandeAchat commande = commande(CommandeAchat.Statut.PARTIELLEMENT_RECUE);
        LigneCommandeAchat ligne = ligne(commande, "30", "25");
        when(commandeRepository.findById(5L)).thenReturn(Optional.of(commande));
        when(ligneCommandeRepository.findByCommandeId(5L)).thenReturn(List.of(ligne));

        receptions.recevoirTout(5L, null, null);

        assertThat(stock.getQuantite()).isEqualByComparingTo("15");
        assertThat(commande.getStatut()).isEqualTo(CommandeAchat.Statut.RECUE);
    }
}
