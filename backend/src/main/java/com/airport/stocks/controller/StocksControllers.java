package com.airport.stocks.controller;

import com.airport.common.crud.CrudController;
import com.airport.common.crud.CrudService;
import com.airport.common.crud.Indicateur;
import com.airport.stocks.dto.StocksDto;
import com.airport.stocks.service.AchatServices;
import com.airport.stocks.service.MouvementStockService;
import com.airport.stocks.service.StockReferentielServices;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** REST controllers of the purchasing and stock module, under /api/stocks (permissions STOCKS_LIRE / STOCKS_GERER). */
public final class StocksControllers {

    private StocksControllers() {
    }

    @RestController
    @RequestMapping("/api/stocks/entrepots")
    public static class EntrepotController
            extends CrudController<StocksDto.EntrepotRequest, StocksDto.EntrepotResponse> {
        private final StockReferentielServices.EntrepotService service;
        public EntrepotController(StockReferentielServices.EntrepotService service) { this.service = service; }
        @Override protected CrudService<?, StocksDto.EntrepotRequest, StocksDto.EntrepotResponse> service() {
            return service;
        }
    }

    @RestController
    @RequestMapping("/api/stocks/fournisseurs")
    public static class FournisseurController
            extends CrudController<StocksDto.FournisseurRequest, StocksDto.FournisseurResponse> {
        private final StockReferentielServices.FournisseurService service;
        public FournisseurController(StockReferentielServices.FournisseurService service) { this.service = service; }
        @Override protected CrudService<?, StocksDto.FournisseurRequest, StocksDto.FournisseurResponse> service() {
            return service;
        }
    }

    @RestController
    @RequestMapping("/api/stocks/articles")
    public static class ArticleController extends CrudController<StocksDto.ArticleRequest, StocksDto.ArticleResponse> {
        private final StockReferentielServices.ArticleService service;
        public ArticleController(StockReferentielServices.ArticleService service) { this.service = service; }
        @Override protected CrudService<?, StocksDto.ArticleRequest, StocksDto.ArticleResponse> service() {
            return service;
        }
    }

    @RestController
    @RequestMapping("/api/stocks/commandes")
    public static class CommandeController
            extends CrudController<StocksDto.CommandeRequest, StocksDto.CommandeResponse> {
        private final AchatServices.CommandeService service;
        private final AchatServices.ReceptionService receptionService;

        public CommandeController(AchatServices.CommandeService service,
                                  AchatServices.ReceptionService receptionService) {
            this.service = service;
            this.receptionService = receptionService;
        }

        @Override protected CrudService<?, StocksDto.CommandeRequest, StocksDto.CommandeResponse> service() {
            return service;
        }

        @PostMapping("/{id}/envoi")
        public StocksDto.CommandeResponse envoyer(@PathVariable Long id) {
            return service.envoyer(id);
        }

        @PostMapping("/{id}/annulation")
        public StocksDto.CommandeResponse annuler(@PathVariable Long id) {
            return service.annuler(id);
        }

        /** Receives everything that remains on the order. */
        @PostMapping("/{id}/reception")
        @ResponseStatus(HttpStatus.CREATED)
        public StocksDto.ReceptionResponse recevoirTout(@PathVariable Long id,
                                                        @Valid @RequestBody StocksDto.ReceptionCompleteRequest request) {
            return receptionService.recevoirTout(id, request.bonLivraison(), request.commentaire());
        }
    }

    @RestController
    @RequestMapping("/api/stocks/lignes-commande")
    public static class LigneCommandeController
            extends CrudController<StocksDto.LigneCommandeRequest, StocksDto.LigneCommandeResponse> {
        private final AchatServices.LigneCommandeService service;
        private final AchatServices.ReceptionService receptionService;

        public LigneCommandeController(AchatServices.LigneCommandeService service,
                                       AchatServices.ReceptionService receptionService) {
            this.service = service;
            this.receptionService = receptionService;
        }

        @Override
        protected CrudService<?, StocksDto.LigneCommandeRequest, StocksDto.LigneCommandeResponse> service() {
            return service;
        }

        /** Receives part of one order line (partial delivery). */
        @PostMapping("/{id}/reception")
        @ResponseStatus(HttpStatus.CREATED)
        public StocksDto.ReceptionResponse recevoir(@PathVariable Long id,
                                                    @Valid @RequestBody StocksDto.ReceptionLigneRequest request) {
            return receptionService.recevoirLigne(id, request.quantite(), request.bonLivraison(), request.commentaire());
        }
    }

    /**
     * GET  /api/stocks/stocks            quantities per warehouse (read only)
     * GET  /api/stocks/mouvements        history;  POST: exit, inventory, transfer
     * GET  /api/stocks/receptions, /api/stocks/lignes-reception
     * GET  /api/stocks/tableau-de-bord
     */
    @RestController
    @RequestMapping("/api/stocks")
    public static class StockController {
        private final StockReferentielServices.StockQueryService queryService;
        private final MouvementStockService mouvementService;

        public StockController(StockReferentielServices.StockQueryService queryService,
                               MouvementStockService mouvementService) {
            this.queryService = queryService;
            this.mouvementService = mouvementService;
        }

        @GetMapping("/stocks")
        public List<StocksDto.StockResponse> stocks(@RequestParam Map<String, String> filters) {
            return queryService.stocks(filters);
        }

        @GetMapping("/mouvements")
        public List<StocksDto.MouvementResponse> mouvements(@RequestParam Map<String, String> filters) {
            return mouvementService.findAll(filters);
        }

        @PostMapping("/mouvements")
        @ResponseStatus(HttpStatus.CREATED)
        public StocksDto.MouvementResponse enregistrer(@Valid @RequestBody StocksDto.MouvementRequest request) {
            return mouvementService.enregistrer(request);
        }

        @GetMapping("/receptions")
        public List<StocksDto.ReceptionResponse> receptions(@RequestParam Map<String, String> filters) {
            return queryService.receptions(filters);
        }

        @GetMapping("/lignes-reception")
        public List<StocksDto.LigneReceptionResponse> lignesReception(@RequestParam Map<String, String> filters) {
            return queryService.lignesReception(filters);
        }

        @GetMapping("/tableau-de-bord")
        public List<Indicateur> tableauDeBord() {
            return queryService.indicateurs();
        }
    }
}
