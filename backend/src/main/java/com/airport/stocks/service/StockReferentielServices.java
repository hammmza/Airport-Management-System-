package com.airport.stocks.service;

import com.airport.common.crud.CrudService;
import com.airport.common.crud.Indicateur;
import com.airport.common.util.Enums;
import com.airport.common.util.Textes;
import com.airport.operations.repository.TerminalRepository;
import com.airport.stocks.dto.StocksDto.ArticleRequest;
import com.airport.stocks.dto.StocksDto.ArticleResponse;
import com.airport.stocks.dto.StocksDto.EntrepotRequest;
import com.airport.stocks.dto.StocksDto.EntrepotResponse;
import com.airport.stocks.dto.StocksDto.FournisseurRequest;
import com.airport.stocks.dto.StocksDto.FournisseurResponse;
import com.airport.stocks.dto.StocksDto.LigneReceptionResponse;
import com.airport.stocks.dto.StocksDto.ReceptionResponse;
import com.airport.stocks.dto.StocksDto.StockResponse;
import com.airport.stocks.entity.ArticleStock;
import com.airport.stocks.entity.CommandeAchat;
import com.airport.stocks.entity.Entrepot;
import com.airport.stocks.entity.Fournisseur;
import com.airport.stocks.entity.StockEntrepot;
import com.airport.stocks.repository.ArticleStockRepository;
import com.airport.stocks.repository.CommandeAchatRepository;
import com.airport.stocks.repository.EntrepotRepository;
import com.airport.stocks.repository.FournisseurRepository;
import com.airport.stocks.repository.LigneReceptionAchatRepository;
import com.airport.stocks.repository.ReceptionAchatRepository;
import com.airport.stocks.repository.StockEntrepotRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

/** Warehouses, suppliers, items (with their total stock and alert), stock views and dashboard. */
public final class StockReferentielServices {

    private StockReferentielServices() {
    }

    @Service
    public static class EntrepotService extends CrudService<Entrepot, EntrepotRequest, EntrepotResponse> {
        private final EntrepotRepository repository;
        private final TerminalRepository terminalRepository;

        public EntrepotService(EntrepotRepository repository, TerminalRepository terminalRepository) {
            this.repository = repository;
            this.terminalRepository = terminalRepository;
        }

        @Override protected JpaRepository<Entrepot, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Entrepôt"; }
        @Override protected Entrepot newEntity() { return new Entrepot(); }
        @Override protected Sort sort() { return Sort.by("code"); }

        @Override
        protected void apply(EntrepotRequest request, Entrepot entity) {
            entity.setCode(Textes.majuscules(request.code()));
            entity.setNom(request.nom().trim());
            entity.setTerminal(trouver(terminalRepository, request.terminalId(), "Terminal"));
            entity.setAdresse(Textes.nettoyer(request.adresse()));
            entity.setActif(request.actif() == null || request.actif());
        }

        @Override
        protected EntrepotResponse toResponse(Entrepot entity) {
            return EntrepotResponse.from(entity);
        }
    }

    @Service
    public static class FournisseurService extends CrudService<Fournisseur, FournisseurRequest, FournisseurResponse> {
        private final FournisseurRepository repository;

        public FournisseurService(FournisseurRepository repository) {
            this.repository = repository;
        }

        @Override protected JpaRepository<Fournisseur, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Fournisseur"; }
        @Override protected Fournisseur newEntity() { return new Fournisseur(); }
        @Override protected Sort sort() { return Sort.by("raisonSociale"); }

        @Override
        protected void apply(FournisseurRequest request, Fournisseur entity) {
            entity.setCode(Textes.majuscules(request.code()));
            entity.setRaisonSociale(request.raisonSociale().trim());
            entity.setEmail(Textes.nettoyer(request.email()));
            entity.setTelephone(Textes.nettoyer(request.telephone()));
            entity.setAdresse(Textes.nettoyer(request.adresse()));
            entity.setDelaiLivraisonJours(request.delaiLivraisonJours() != null ? request.delaiLivraisonJours() : 7);
            entity.setActif(request.actif() == null || request.actif());
        }

        @Override
        protected FournisseurResponse toResponse(Fournisseur entity) {
            return FournisseurResponse.from(entity);
        }
    }

    /**
     * Items. The stock is NOT editable here (it comes from movements); the average price is
     * computed at each reception. Filter ?alerte=true = items at or below their alert threshold.
     */
    @Service
    public static class ArticleService extends CrudService<ArticleStock, ArticleRequest, ArticleResponse> {
        private final ArticleStockRepository repository;
        private final MouvementStockService mouvementService;

        public ArticleService(ArticleStockRepository repository, MouvementStockService mouvementService) {
            this.repository = repository;
            this.mouvementService = mouvementService;
        }

        @Override protected JpaRepository<ArticleStock, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Article"; }
        @Override protected ArticleStock newEntity() { return new ArticleStock(); }
        @Override protected Sort sort() { return Sort.by("reference"); }

        @Override
        public List<ArticleResponse> findAll(Map<String, String> filters) {
            boolean alerte = "true".equals(filter(filters, "alerte"));
            String categorie = filter(filters, "categorie");
            return repository.findAll(sort()).stream()
                    .filter(a -> categorie == null || a.getCategorie().name().equals(categorie))
                    .map(this::toResponse)
                    .filter(a -> !alerte || (a.enAlerte() && Boolean.TRUE.equals(a.actif())))
                    .toList();
        }

        @Override
        protected void apply(ArticleRequest request, ArticleStock entity) {
            entity.setReference(Textes.majuscules(request.reference()));
            entity.setDesignation(request.designation().trim());
            entity.setCategorie(Enums.required(ArticleStock.Categorie.class, request.categorie(), "Catégorie"));
            entity.setUnite(Enums.required(ArticleStock.Unite.class, request.unite(), "Unité"));
            entity.setSeuilAlerte(request.seuilAlerte());
            entity.setActif(request.actif() == null || request.actif());
        }

        @Override
        protected ArticleResponse toResponse(ArticleStock entity) {
            BigDecimal total = entity.getId() == null ? BigDecimal.ZERO : mouvementService.quantiteTotale(entity.getId());
            return ArticleResponse.from(entity, total);
        }
    }

    /** Read-only views: stock per warehouse, receptions, dashboard. */
    @Service
    @Transactional(readOnly = true)
    public static class StockQueryService {
        private final StockEntrepotRepository stockRepository;
        private final ReceptionAchatRepository receptionRepository;
        private final LigneReceptionAchatRepository ligneReceptionRepository;
        private final ArticleService articleService;
        private final CommandeAchatRepository commandeRepository;

        public StockQueryService(StockEntrepotRepository stockRepository, ReceptionAchatRepository receptionRepository,
                                 LigneReceptionAchatRepository ligneReceptionRepository, ArticleService articleService,
                                 CommandeAchatRepository commandeRepository) {
            this.stockRepository = stockRepository;
            this.receptionRepository = receptionRepository;
            this.ligneReceptionRepository = ligneReceptionRepository;
            this.articleService = articleService;
            this.commandeRepository = commandeRepository;
        }

        /** Filters: ?entrepotId=, ?articleId=. */
        public List<StockResponse> stocks(Map<String, String> filters) {
            String entrepotId = filters.get("entrepotId");
            String articleId = filters.get("articleId");
            return stockRepository.findAll(Sort.by("article.reference")).stream()
                    .filter(s -> entrepotId == null || entrepotId.isBlank()
                            || s.getEntrepot().getId().toString().equals(entrepotId))
                    .filter(s -> articleId == null || articleId.isBlank()
                            || s.getArticle().getId().toString().equals(articleId))
                    .map(StockResponse::from)
                    .toList();
        }

        public List<ReceptionResponse> receptions(Map<String, String> filters) {
            String commandeId = filters.get("commandeId");
            return receptionRepository.findAll(Sort.by(Sort.Direction.DESC, "dateReception")).stream()
                    .filter(r -> commandeId == null || commandeId.isBlank()
                            || r.getCommande().getId().toString().equals(commandeId))
                    .map(ReceptionResponse::from)
                    .toList();
        }

        public List<LigneReceptionResponse> lignesReception(Map<String, String> filters) {
            String receptionId = filters.get("receptionId");
            return ligneReceptionRepository.findAll(Sort.by(Sort.Direction.DESC, "id")).stream()
                    .filter(l -> receptionId == null || receptionId.isBlank()
                            || l.getReception().getId().toString().equals(receptionId))
                    .map(LigneReceptionResponse::from)
                    .toList();
        }

        public List<Indicateur> indicateurs() {
            List<ArticleResponse> articles = articleService.findAll(Map.of());
            long alertes = articles.stream().filter(a -> a.enAlerte() && Boolean.TRUE.equals(a.actif())).count();
            BigDecimal valeur = stockRepository.findAll().stream()
                    .map(StockEntrepot::getQuantite)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal valeurStock = stockRepository.findAll().stream()
                    .map(s -> s.getQuantite().multiply(s.getArticle().getPrixUnitaireMoyen()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(3, RoundingMode.HALF_UP);
            List<CommandeAchat> commandes = commandeRepository.findAll();
            long enAttente = commandes.stream().filter(c -> c.getStatut() == CommandeAchat.Statut.ENVOYEE
                    || c.getStatut() == CommandeAchat.Statut.PARTIELLEMENT_RECUE).count();
            long brouillons = commandes.stream().filter(c -> c.getStatut() == CommandeAchat.Statut.BROUILLON).count();
            return List.of(
                    Indicateur.of("Articles en alerte", alertes, "stock au seuil ou en dessous",
                            alertes > 0 ? "danger" : "success"),
                    Indicateur.of("Valeur du stock", valeurStock + " DT", "au prix moyen pondéré", "info"),
                    Indicateur.of("Quantité en stock", valeur.stripTrailingZeros().toPlainString(), "toutes unités",
                            "neutral"),
                    Indicateur.of("Commandes à recevoir", enAttente, "envoyées ou reçues en partie",
                            enAttente > 0 ? "warning" : "neutral"),
                    Indicateur.of("Commandes en brouillon", brouillons, "pas encore envoyées", "neutral"),
                    Indicateur.of("Articles suivis", articles.size(), "références", "neutral"));
        }
    }
}
