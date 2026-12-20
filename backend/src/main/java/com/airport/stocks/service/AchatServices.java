package com.airport.stocks.service;

import com.airport.common.crud.CrudService;
import com.airport.common.exception.BusinessRuleException;
import com.airport.common.util.CurrentUser;
import com.airport.common.util.Textes;
import com.airport.stocks.dto.StocksDto.CommandeRequest;
import com.airport.stocks.dto.StocksDto.CommandeResponse;
import com.airport.stocks.dto.StocksDto.LigneCommandeRequest;
import com.airport.stocks.dto.StocksDto.LigneCommandeResponse;
import com.airport.stocks.dto.StocksDto.ReceptionResponse;
import com.airport.stocks.entity.ArticleStock;
import com.airport.stocks.entity.CommandeAchat;
import com.airport.stocks.entity.Fournisseur;
import com.airport.stocks.entity.LigneCommandeAchat;
import com.airport.stocks.entity.LigneReceptionAchat;
import com.airport.stocks.entity.MouvementStock;
import com.airport.stocks.entity.ReceptionAchat;
import com.airport.stocks.repository.ArticleStockRepository;
import com.airport.stocks.repository.CommandeAchatRepository;
import com.airport.stocks.repository.EntrepotRepository;
import com.airport.stocks.repository.FournisseurRepository;
import com.airport.stocks.repository.LigneCommandeAchatRepository;
import com.airport.stocks.repository.LigneReceptionAchatRepository;
import com.airport.stocks.repository.ReceptionAchatRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Purchase orders, their lines and receptions. */
public final class AchatServices {

    private AchatServices() {
    }

    /**
     * Purchase orders. Number CA-YYYY-NNNNN given at creation. Only a draft can be modified or deleted;
     * sending needs at least one line; cancelling is impossible once something was received.
     * NOTHING here changes the stock: see ReceptionService.
     */
    @Service
    public static class CommandeService extends CrudService<CommandeAchat, CommandeRequest, CommandeResponse> {
        private final CommandeAchatRepository repository;
        private final FournisseurRepository fournisseurRepository;
        private final EntrepotRepository entrepotRepository;
        private final LigneCommandeAchatRepository ligneRepository;

        public CommandeService(CommandeAchatRepository repository, FournisseurRepository fournisseurRepository,
                               EntrepotRepository entrepotRepository, LigneCommandeAchatRepository ligneRepository) {
            this.repository = repository;
            this.fournisseurRepository = fournisseurRepository;
            this.entrepotRepository = entrepotRepository;
            this.ligneRepository = ligneRepository;
        }

        @Override protected JpaRepository<CommandeAchat, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Commande d'achat"; }
        @Override protected CommandeAchat newEntity() { return new CommandeAchat(); }
        @Override protected Sort sort() { return Sort.by(Sort.Direction.DESC, "dateCommande", "id"); }

        @Override
        protected List<CommandeAchat> search(Map<String, String> filters) {
            String statut = filter(filters, "statut");
            Long fournisseurId = filterLong(filters, "fournisseurId");
            return repository.findAll(sort()).stream()
                    .filter(c -> statut == null || c.getStatut().name().equals(statut))
                    .filter(c -> fournisseurId == null || Objects.equals(c.getFournisseur().getId(), fournisseurId))
                    .toList();
        }

        @Override
        protected void apply(CommandeRequest request, CommandeAchat commande) {
            verifierBrouillon(commande);
            Fournisseur fournisseur = trouver(fournisseurRepository, request.fournisseurId(), "Fournisseur");
            if (!Boolean.TRUE.equals(fournisseur.getActif())) {
                throw new BusinessRuleException("Le fournisseur " + fournisseur.getRaisonSociale() + " est inactif.");
            }
            if (request.dateLivraisonPrevue() != null && request.dateLivraisonPrevue().isBefore(request.dateCommande())) {
                throw new BusinessRuleException("La livraison prévue est avant la date de commande.");
            }
            commande.setFournisseur(fournisseur);
            commande.setEntrepot(trouver(entrepotRepository, request.entrepotId(), "Entrepôt"));
            commande.setDateCommande(request.dateCommande());
            commande.setDateLivraisonPrevue(request.dateLivraisonPrevue() != null ? request.dateLivraisonPrevue()
                    : request.dateCommande().plusDays(fournisseur.getDelaiLivraisonJours()));
            commande.setCommentaire(Textes.nettoyer(request.commentaire()));
            if (commande.getNumero() == null) {
                String prefixe = "CA-" + request.dateCommande().getYear() + "-";
                commande.setNumero(prefixe + String.format("%05d", repository.countByNumeroStartingWith(prefixe) + 1));
            }
        }

        @Override
        protected void beforeDelete(CommandeAchat commande) {
            verifierBrouillon(commande);
        }

        /** POST /api/stocks/commandes/{id}/envoi */
        @Transactional
        public CommandeResponse envoyer(Long id) {
            CommandeAchat commande = findEntity(id);
            verifierBrouillon(commande);
            if (ligneRepository.findByCommandeId(id).isEmpty()) {
                throw new BusinessRuleException("Une commande sans ligne ne peut pas être envoyée.");
            }
            commande.setStatut(CommandeAchat.Statut.ENVOYEE);
            return toResponse(commande);
        }

        /** POST /api/stocks/commandes/{id}/annulation */
        @Transactional
        public CommandeResponse annuler(Long id) {
            CommandeAchat commande = findEntity(id);
            boolean dejaRecu = ligneRepository.findByCommandeId(id).stream()
                    .anyMatch(l -> l.getQuantiteRecue().signum() > 0);
            if (dejaRecu || commande.getStatut() == CommandeAchat.Statut.RECUE
                    || commande.getStatut() == CommandeAchat.Statut.ANNULEE) {
                throw new BusinessRuleException("Cette commande ne peut plus être annulée.");
            }
            commande.setStatut(CommandeAchat.Statut.ANNULEE);
            return toResponse(commande);
        }

        static void verifierBrouillon(CommandeAchat commande) {
            if (commande.getId() != null && commande.getStatut() != CommandeAchat.Statut.BROUILLON) {
                throw new BusinessRuleException("La commande " + commande.getNumero()
                        + " a été envoyée : elle ne peut plus être modifiée.");
            }
        }

        @Override
        protected CommandeResponse toResponse(CommandeAchat entity) {
            return CommandeResponse.from(entity);
        }
    }

    /** Order lines: only on a draft order; one line per item; the order total is recomputed. */
    @Service
    public static class LigneCommandeService
            extends CrudService<LigneCommandeAchat, LigneCommandeRequest, LigneCommandeResponse> {
        private final LigneCommandeAchatRepository repository;
        private final CommandeAchatRepository commandeRepository;
        private final ArticleStockRepository articleRepository;

        public LigneCommandeService(LigneCommandeAchatRepository repository, CommandeAchatRepository commandeRepository,
                                    ArticleStockRepository articleRepository) {
            this.repository = repository;
            this.commandeRepository = commandeRepository;
            this.articleRepository = articleRepository;
        }

        @Override protected JpaRepository<LigneCommandeAchat, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Ligne de commande"; }
        @Override protected LigneCommandeAchat newEntity() { return new LigneCommandeAchat(); }

        @Override
        protected List<LigneCommandeAchat> search(Map<String, String> filters) {
            Long commandeId = filterLong(filters, "commandeId");
            boolean aRecevoir = "true".equals(filter(filters, "aRecevoir"));
            return repository.findAll(sort()).stream()
                    .filter(l -> commandeId == null || Objects.equals(l.getCommande().getId(), commandeId))
                    .filter(l -> !aRecevoir || (l.resteARecevoir().signum() > 0
                            && (l.getCommande().getStatut() == CommandeAchat.Statut.ENVOYEE
                            || l.getCommande().getStatut() == CommandeAchat.Statut.PARTIELLEMENT_RECUE)))
                    .toList();
        }

        @Override
        protected void apply(LigneCommandeRequest request, LigneCommandeAchat ligne) {
            CommandeAchat commande = trouver(commandeRepository, request.commandeId(), "Commande d'achat");
            CommandeService.verifierBrouillon(commande);
            ArticleStock article = trouver(articleRepository, request.articleId(), "Article");
            boolean memeArticle = ligne.getId() != null && Objects.equals(ligne.getArticle().getId(), article.getId());
            if (!memeArticle && repository.existsByCommandeIdAndArticleId(commande.getId(), article.getId())) {
                throw new BusinessRuleException("Cet article est déjà sur la commande : modifiez sa quantité.");
            }
            ligne.setCommande(commande);
            ligne.setArticle(article);
            ligne.setQuantiteCommandee(request.quantiteCommandee());
            ligne.setPrixUnitaire(request.prixUnitaire());
        }

        @Override
        @Transactional
        public LigneCommandeResponse create(LigneCommandeRequest request) {
            LigneCommandeResponse response = super.create(request);
            recalculerTotal(request.commandeId());
            return response;
        }

        @Override
        @Transactional
        public LigneCommandeResponse update(Long id, LigneCommandeRequest request) {
            LigneCommandeResponse response = super.update(id, request);
            recalculerTotal(request.commandeId());
            return response;
        }

        @Override
        protected void beforeDelete(LigneCommandeAchat ligne) {
            CommandeService.verifierBrouillon(ligne.getCommande());
        }

        @Override
        @Transactional
        public void delete(Long id) {
            Long commandeId = findEntity(id).getCommande().getId();
            super.delete(id);
            recalculerTotal(commandeId);
        }

        private void recalculerTotal(Long commandeId) {
            CommandeAchat commande = trouver(commandeRepository, commandeId, "Commande d'achat");
            commande.setTotalHt(repository.findByCommandeId(commandeId).stream()
                    .map(l -> l.getQuantiteCommandee().multiply(l.getPrixUnitaire()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(3, RoundingMode.HALF_UP));
        }

        @Override
        protected LigneCommandeResponse toResponse(LigneCommandeAchat entity) {
            return LigneCommandeResponse.from(entity);
        }
    }

    /**
     * Receptions: the ONLY way purchased items enter the stock.
     *  - only on a sent or partially received order;
     *  - a line never receives more than what remains (ordered - already received);
     *  - each received quantity becomes a RECEPTION movement in the order's warehouse;
     *  - the item's average price is updated (weighted by quantities);
     *  - the order becomes PARTIELLEMENT_RECUE or RECUE.
     */
    @Component
    public static class ReceptionService {
        private final ReceptionAchatRepository repository;
        private final LigneReceptionAchatRepository ligneReceptionRepository;
        private final CommandeAchatRepository commandeRepository;
        private final LigneCommandeAchatRepository ligneCommandeRepository;
        private final MouvementStockService mouvementService;
        private final Clock clock;

        public ReceptionService(ReceptionAchatRepository repository,
                                LigneReceptionAchatRepository ligneReceptionRepository,
                                CommandeAchatRepository commandeRepository,
                                LigneCommandeAchatRepository ligneCommandeRepository,
                                MouvementStockService mouvementService, Clock clock) {
            this.repository = repository;
            this.ligneReceptionRepository = ligneReceptionRepository;
            this.commandeRepository = commandeRepository;
            this.ligneCommandeRepository = ligneCommandeRepository;
            this.mouvementService = mouvementService;
            this.clock = clock;
        }

        /** POST /api/stocks/lignes-commande/{id}/reception : part of one line. */
        @Transactional
        public ReceptionResponse recevoirLigne(Long ligneId, BigDecimal quantite, String bonLivraison,
                                               String commentaire) {
            LigneCommandeAchat ligne = ligneCommandeRepository.findById(ligneId)
                    .orElseThrow(() -> new BusinessRuleException("Ligne de commande introuvable."));
            Map<LigneCommandeAchat, BigDecimal> quantites = new LinkedHashMap<>();
            quantites.put(ligne, quantite);
            return recevoir(ligne.getCommande(), quantites, bonLivraison, commentaire);
        }

        /** POST /api/stocks/commandes/{id}/reception : everything that remains on the order. */
        @Transactional
        public ReceptionResponse recevoirTout(Long commandeId, String bonLivraison, String commentaire) {
            CommandeAchat commande = commandeRepository.findById(commandeId)
                    .orElseThrow(() -> new BusinessRuleException("Commande introuvable."));
            Map<LigneCommandeAchat, BigDecimal> quantites = new LinkedHashMap<>();
            for (LigneCommandeAchat ligne : ligneCommandeRepository.findByCommandeId(commandeId)) {
                if (ligne.resteARecevoir().signum() > 0) {
                    quantites.put(ligne, ligne.resteARecevoir());
                }
            }
            if (quantites.isEmpty()) {
                throw new BusinessRuleException("Tout a déjà été reçu sur cette commande.");
            }
            return recevoir(commande, quantites, bonLivraison, commentaire);
        }

        ReceptionResponse recevoir(CommandeAchat commande, Map<LigneCommandeAchat, BigDecimal> quantites,
                                   String bonLivraison, String commentaire) {
            if (commande.getStatut() != CommandeAchat.Statut.ENVOYEE
                    && commande.getStatut() != CommandeAchat.Statut.PARTIELLEMENT_RECUE) {
                throw new BusinessRuleException("On ne réceptionne qu'une commande envoyée (statut actuel : "
                        + commande.getStatut() + ").");
            }
            ReceptionAchat reception = new ReceptionAchat();
            int annee = LocalDateTime.now(clock).getYear();
            String prefixe = "RC-" + annee + "-";
            reception.setNumero(prefixe + String.format("%05d", repository.countByNumeroStartingWith(prefixe) + 1));
            reception.setCommande(commande);
            reception.setDateReception(LocalDateTime.now(clock));
            reception.setBonLivraison(Textes.nettoyer(bonLivraison));
            reception.setCommentaire(Textes.nettoyer(commentaire));
            reception.setRecuPar(CurrentUser.email());
            repository.save(reception);

            for (Map.Entry<LigneCommandeAchat, BigDecimal> entree : quantites.entrySet()) {
                LigneCommandeAchat ligne = entree.getKey();
                BigDecimal quantite = entree.getValue();
                if (quantite.signum() <= 0) {
                    throw new BusinessRuleException("La quantité reçue doit être positive.");
                }
                if (quantite.compareTo(ligne.resteARecevoir()) > 0) {
                    throw new BusinessRuleException("Trop reçu pour " + ligne.getArticle().getReference()
                            + " : il reste " + ligne.resteARecevoir() + " à recevoir.");
                }
                ArticleStock article = ligne.getArticle();
                BigDecimal stockAvant = mouvementService.quantiteTotale(article.getId());
                article.setPrixUnitaireMoyen(prixMoyen(stockAvant, article.getPrixUnitaireMoyen(), quantite,
                        ligne.getPrixUnitaire()));

                LigneReceptionAchat ligneReception = new LigneReceptionAchat();
                ligneReception.setReception(reception);
                ligneReception.setLigneCommande(ligne);
                ligneReception.setQuantiteRecue(quantite);
                ligneReceptionRepository.save(ligneReception);
                ligne.setQuantiteRecue(ligne.getQuantiteRecue().add(quantite));

                mouvementService.appliquer(article, commande.getEntrepot(), MouvementStock.Type.RECEPTION, quantite,
                        reception.getNumero(), "Commande " + commande.getNumero());
            }

            boolean toutRecu = ligneCommandeRepository.findByCommandeId(commande.getId()).stream()
                    .allMatch(l -> l.resteARecevoir().signum() <= 0);
            commande.setStatut(toutRecu ? CommandeAchat.Statut.RECUE : CommandeAchat.Statut.PARTIELLEMENT_RECUE);
            return ReceptionResponse.from(reception);
        }

        /** Weighted average price after an entry: (stock x old price + qty x new price) / (stock + qty). */
        static BigDecimal prixMoyen(BigDecimal stock, BigDecimal prixActuel, BigDecimal quantite, BigDecimal prix) {
            BigDecimal total = stock.add(quantite);
            if (total.signum() <= 0) {
                return prix;
            }
            return stock.multiply(prixActuel).add(quantite.multiply(prix)).divide(total, 3, RoundingMode.HALF_UP);
        }
    }
}
