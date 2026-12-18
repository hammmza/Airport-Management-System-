package com.airport.stocks.service;

import com.airport.common.exception.BusinessRuleException;
import com.airport.common.exception.ResourceNotFoundException;
import com.airport.common.util.CurrentUser;
import com.airport.common.util.Enums;
import com.airport.common.util.Textes;
import com.airport.stocks.dto.StocksDto.MouvementRequest;
import com.airport.stocks.dto.StocksDto.MouvementResponse;
import com.airport.stocks.entity.ArticleStock;
import com.airport.stocks.entity.Entrepot;
import com.airport.stocks.entity.MouvementStock;
import com.airport.stocks.entity.StockEntrepot;
import com.airport.stocks.repository.ArticleStockRepository;
import com.airport.stocks.repository.EntrepotRepository;
import com.airport.stocks.repository.MouvementStockRepository;
import com.airport.stocks.repository.StockEntrepotRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * The ONLY place where stock quantities change. Every change is a recorded movement
 * (+ entry / - exit) and the warehouse stock is updated in the same transaction,
 * so the stock always equals the sum of its movements and never goes below zero.
 */
@Service
@Transactional(readOnly = true)
public class MouvementStockService {

    private final MouvementStockRepository repository;
    private final StockEntrepotRepository stockRepository;
    private final ArticleStockRepository articleRepository;
    private final EntrepotRepository entrepotRepository;
    private final Clock clock;

    public MouvementStockService(MouvementStockRepository repository, StockEntrepotRepository stockRepository,
                                 ArticleStockRepository articleRepository, EntrepotRepository entrepotRepository,
                                 Clock clock) {
        this.repository = repository;
        this.stockRepository = stockRepository;
        this.articleRepository = articleRepository;
        this.entrepotRepository = entrepotRepository;
        this.clock = clock;
    }

    /** Filters: ?articleId=, ?entrepotId=, ?type=. */
    public List<MouvementResponse> findAll(Map<String, String> filters) {
        String articleId = filters.get("articleId");
        String entrepotId = filters.get("entrepotId");
        String type = filters.get("type");
        return repository.findAll(Sort.by(Sort.Direction.DESC, "dateMouvement", "id")).stream()
                .filter(m -> vide(articleId) || m.getArticle().getId().toString().equals(articleId))
                .filter(m -> vide(entrepotId) || m.getEntrepot().getId().toString().equals(entrepotId))
                .filter(m -> vide(type) || m.getTypeMouvement().name().equals(type))
                .map(MouvementResponse::from)
                .toList();
    }

    /** A manual movement: exit, inventory count or transfer (receptions come from purchase orders). */
    @Transactional
    public MouvementResponse enregistrer(MouvementRequest request) {
        ArticleStock article = articleRepository.findById(request.articleId())
                .orElseThrow(() -> new ResourceNotFoundException("Article", request.articleId()));
        Entrepot entrepot = entrepotRepository.findById(request.entrepotId())
                .orElseThrow(() -> new ResourceNotFoundException("Entrepôt", request.entrepotId()));
        MouvementStock.Type type = Enums.required(MouvementStock.Type.class, request.typeMouvement(), "Type");
        String motif = Textes.nettoyer(request.motif());

        return switch (type) {
            case RECEPTION -> throw new BusinessRuleException(
                    "Une entrée en stock se fait par la réception d'une commande d'achat.");
            case SORTIE -> {
                exigerPositive(request.quantite());
                yield MouvementResponse.from(appliquer(article, entrepot, MouvementStock.Type.SORTIE,
                        request.quantite().negate(), null, motif));
            }
            case INVENTAIRE -> {
                BigDecimal ecart = request.quantite().subtract(quantite(article, entrepot));
                if (ecart.signum() == 0) {
                    throw new BusinessRuleException("La quantité comptée est égale au stock : aucun écart à enregistrer.");
                }
                yield MouvementResponse.from(appliquer(article, entrepot, MouvementStock.Type.INVENTAIRE, ecart,
                        null, motif != null ? motif : "Écart d'inventaire"));
            }
            case TRANSFERT -> {
                exigerPositive(request.quantite());
                if (request.entrepotDestinationId() == null
                        || Objects.equals(request.entrepotDestinationId(), entrepot.getId())) {
                    throw new BusinessRuleException("Choisissez un entrepôt de destination différent.");
                }
                Entrepot destination = entrepotRepository.findById(request.entrepotDestinationId())
                        .orElseThrow(() -> new ResourceNotFoundException("Entrepôt", request.entrepotDestinationId()));
                String reference = "TR " + entrepot.getCode() + "→" + destination.getCode();
                MouvementStock sortie = appliquer(article, entrepot, MouvementStock.Type.TRANSFERT,
                        request.quantite().negate(), reference, motif);
                appliquer(article, destination, MouvementStock.Type.TRANSFERT, request.quantite(), reference, motif);
                yield MouvementResponse.from(sortie);
            }
        };
    }

    /**
     * Records a movement and updates the warehouse stock.
     * @param quantite positive for an entry, negative for an exit
     */
    @Transactional
    public MouvementStock appliquer(ArticleStock article, Entrepot entrepot, MouvementStock.Type type,
                                    BigDecimal quantite, String reference, String motif) {
        StockEntrepot stock = stockRepository.findByArticleIdAndEntrepotId(article.getId(), entrepot.getId())
                .orElseGet(() -> {
                    StockEntrepot nouveau = new StockEntrepot();
                    nouveau.setArticle(article);
                    nouveau.setEntrepot(entrepot);
                    return nouveau;
                });
        BigDecimal nouvelleQuantite = stock.getQuantite().add(quantite);
        if (nouvelleQuantite.signum() < 0) {
            throw new BusinessRuleException("Stock insuffisant de " + article.getReference() + " dans "
                    + entrepot.getCode() + " : " + stock.getQuantite() + " disponible(s).");
        }
        stock.setQuantite(nouvelleQuantite);
        stockRepository.save(stock);

        MouvementStock mouvement = new MouvementStock();
        mouvement.setArticle(article);
        mouvement.setEntrepot(entrepot);
        mouvement.setTypeMouvement(type);
        mouvement.setQuantite(quantite);
        mouvement.setDateMouvement(LocalDateTime.now(clock));
        mouvement.setReference(reference);
        mouvement.setMotif(motif);
        mouvement.setAuteur(CurrentUser.email());
        return repository.save(mouvement);
    }

    /** Current quantity of an item in a warehouse (0 if never stocked there). */
    public BigDecimal quantite(ArticleStock article, Entrepot entrepot) {
        return stockRepository.findByArticleIdAndEntrepotId(article.getId(), entrepot.getId())
                .map(StockEntrepot::getQuantite).orElse(BigDecimal.ZERO);
    }

    /** Quantity of an item in all warehouses. */
    public BigDecimal quantiteTotale(Long articleId) {
        return stockRepository.findByArticleId(articleId).stream()
                .map(StockEntrepot::getQuantite).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static void exigerPositive(BigDecimal quantite) {
        if (quantite.signum() <= 0) {
            throw new BusinessRuleException("La quantité doit être positive.");
        }
    }

    private static boolean vide(String value) {
        return value == null || value.isBlank();
    }
}
