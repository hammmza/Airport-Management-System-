package com.airport.stocks.dto;

import com.airport.stocks.entity.ArticleStock;
import com.airport.stocks.entity.CommandeAchat;
import com.airport.stocks.entity.Entrepot;
import com.airport.stocks.entity.Fournisseur;
import com.airport.stocks.entity.LigneCommandeAchat;
import com.airport.stocks.entity.LigneReceptionAchat;
import com.airport.stocks.entity.MouvementStock;
import com.airport.stocks.entity.ReceptionAchat;
import com.airport.stocks.entity.StockEntrepot;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Warehouses, suppliers, items, stock, movements, purchase orders and receptions. */
public final class StocksDto {

    private StocksDto() {
    }

    // ---------- warehouse ----------
    public record EntrepotRequest(@NotBlank @Size(max = 10) String code, @NotBlank @Size(max = 100) String nom,
                                  Long terminalId, @Size(max = 200) String adresse, Boolean actif) {
    }

    public record EntrepotResponse(Long id, String code, String nom, Long terminalId, String terminalCode,
                                   String adresse, Boolean actif) {
        public static EntrepotResponse from(Entrepot e) {
            return new EntrepotResponse(e.getId(), e.getCode(), e.getNom(),
                    e.getTerminal() != null ? e.getTerminal().getId() : null,
                    e.getTerminal() != null ? e.getTerminal().getCode() : null, e.getAdresse(), e.getActif());
        }
    }

    // ---------- supplier ----------
    public record FournisseurRequest(@NotBlank @Size(max = 15) String code,
                                     @NotBlank @Size(max = 150) String raisonSociale,
                                     @Email @Size(max = 150) String email, @Size(max = 20) String telephone,
                                     @Size(max = 250) String adresse, @Min(0) Integer delaiLivraisonJours,
                                     Boolean actif) {
    }

    public record FournisseurResponse(Long id, String code, String raisonSociale, String libelle, String email,
                                      String telephone, String adresse, Integer delaiLivraisonJours, Boolean actif) {
        public static FournisseurResponse from(Fournisseur f) {
            return new FournisseurResponse(f.getId(), f.getCode(), f.getRaisonSociale(),
                    f.getCode() + " — " + f.getRaisonSociale(), f.getEmail(), f.getTelephone(), f.getAdresse(),
                    f.getDelaiLivraisonJours(), f.getActif());
        }
    }

    // ---------- item ----------
    public record ArticleRequest(@NotBlank @Size(max = 20) String reference,
                                 @NotBlank @Size(max = 150) String designation, @NotBlank String categorie,
                                 @NotBlank String unite, @NotNull @DecimalMin("0") BigDecimal seuilAlerte,
                                 Boolean actif) {
    }

    /** @param stockTotal quantity in all warehouses; enAlerte = stockTotal <= seuilAlerte */
    public record ArticleResponse(Long id, String reference, String designation, String libelle, String categorie,
                                  String unite, BigDecimal seuilAlerte, BigDecimal prixUnitaireMoyen,
                                  BigDecimal stockTotal, boolean enAlerte, Boolean actif) {
        public static ArticleResponse from(ArticleStock a, BigDecimal stockTotal) {
            return new ArticleResponse(a.getId(), a.getReference(), a.getDesignation(),
                    a.getReference() + " — " + a.getDesignation(), a.getCategorie().name(), a.getUnite().name(),
                    a.getSeuilAlerte(), a.getPrixUnitaireMoyen(), stockTotal,
                    stockTotal.compareTo(a.getSeuilAlerte()) <= 0, a.getActif());
        }
    }

    // ---------- stock (read only) ----------
    public record StockResponse(Long id, Long articleId, String articleReference, String articleDesignation,
                                String unite, Long entrepotId, String entrepotCode, BigDecimal quantite,
                                BigDecimal seuilAlerte, BigDecimal valeur) {
        public static StockResponse from(StockEntrepot s) {
            ArticleStock a = s.getArticle();
            return new StockResponse(s.getId(), a.getId(), a.getReference(), a.getDesignation(), a.getUnite().name(),
                    s.getEntrepot().getId(), s.getEntrepot().getCode(), s.getQuantite(), a.getSeuilAlerte(),
                    s.getQuantite().multiply(a.getPrixUnitaireMoyen()).setScale(3, java.math.RoundingMode.HALF_UP));
        }
    }

    // ---------- movement ----------
    /**
     * A manual movement: SORTIE (quantity taken out), INVENTAIRE (quantity counted: the difference is
     * recorded) or TRANSFERT (quantity moved to entrepotDestinationId). Receptions are made from orders.
     */
    public record MouvementRequest(@NotNull Long articleId, @NotNull Long entrepotId, @NotBlank String typeMouvement,
                                   @NotNull @DecimalMin("0") BigDecimal quantite, Long entrepotDestinationId,
                                   @Size(max = 200) String motif) {
    }

    public record MouvementResponse(Long id, Long articleId, String articleReference, String articleDesignation,
                                    Long entrepotId, String entrepotCode, String typeMouvement, BigDecimal quantite,
                                    LocalDateTime dateMouvement, String reference, String motif, String auteur) {
        public static MouvementResponse from(MouvementStock m) {
            return new MouvementResponse(m.getId(), m.getArticle().getId(), m.getArticle().getReference(),
                    m.getArticle().getDesignation(), m.getEntrepot().getId(), m.getEntrepot().getCode(),
                    m.getTypeMouvement().name(), m.getQuantite(), m.getDateMouvement(), m.getReference(),
                    m.getMotif(), m.getAuteur());
        }
    }

    // ---------- purchase order ----------
    public record CommandeRequest(@NotNull Long fournisseurId, @NotNull Long entrepotId,
                                  @NotNull LocalDate dateCommande, LocalDate dateLivraisonPrevue,
                                  @Size(max = 300) String commentaire) {
    }

    public record CommandeResponse(Long id, String numero, String libelle, Long fournisseurId, String fournisseurNom,
                                   Long entrepotId, String entrepotCode, LocalDate dateCommande,
                                   LocalDate dateLivraisonPrevue, String statut, BigDecimal totalHt,
                                   String commentaire) {
        public static CommandeResponse from(CommandeAchat c) {
            return new CommandeResponse(c.getId(), c.getNumero(),
                    c.getNumero() + " — " + c.getFournisseur().getRaisonSociale(), c.getFournisseur().getId(),
                    c.getFournisseur().getRaisonSociale(), c.getEntrepot().getId(), c.getEntrepot().getCode(),
                    c.getDateCommande(), c.getDateLivraisonPrevue(), c.getStatut().name(), c.getTotalHt(),
                    c.getCommentaire());
        }
    }

    public record LigneCommandeRequest(@NotNull Long commandeId, @NotNull Long articleId,
                                       @NotNull @DecimalMin("0.001") BigDecimal quantiteCommandee,
                                       @NotNull @DecimalMin("0") BigDecimal prixUnitaire) {
    }

    public record LigneCommandeResponse(Long id, Long commandeId, String commandeNumero, String commandeStatut,
                                        Long articleId, String articleLibelle, String unite,
                                        BigDecimal quantiteCommandee, BigDecimal quantiteRecue,
                                        BigDecimal resteARecevoir, BigDecimal prixUnitaire, BigDecimal montantHt) {
        public static LigneCommandeResponse from(LigneCommandeAchat l) {
            ArticleStock a = l.getArticle();
            return new LigneCommandeResponse(l.getId(), l.getCommande().getId(), l.getCommande().getNumero(),
                    l.getCommande().getStatut().name(), a.getId(), a.getReference() + " — " + a.getDesignation(),
                    a.getUnite().name(), l.getQuantiteCommandee(), l.getQuantiteRecue(), l.resteARecevoir(),
                    l.getPrixUnitaire(), l.getQuantiteCommandee().multiply(l.getPrixUnitaire())
                    .setScale(3, java.math.RoundingMode.HALF_UP));
        }
    }

    // ---------- reception ----------
    /** Receive part of one order line. */
    public record ReceptionLigneRequest(@NotNull @DecimalMin("0.001") BigDecimal quantite,
                                        @Size(max = 40) String bonLivraison, @Size(max = 300) String commentaire) {
    }

    /** Receive everything that remains on an order. */
    public record ReceptionCompleteRequest(@Size(max = 40) String bonLivraison, @Size(max = 300) String commentaire) {
    }

    public record ReceptionResponse(Long id, String numero, Long commandeId, String commandeNumero,
                                    String fournisseurNom, LocalDateTime dateReception, String bonLivraison,
                                    String commentaire, String recuPar) {
        public static ReceptionResponse from(ReceptionAchat r) {
            return new ReceptionResponse(r.getId(), r.getNumero(), r.getCommande().getId(),
                    r.getCommande().getNumero(), r.getCommande().getFournisseur().getRaisonSociale(),
                    r.getDateReception(), r.getBonLivraison(), r.getCommentaire(), r.getRecuPar());
        }
    }

    public record LigneReceptionResponse(Long id, Long receptionId, String receptionNumero, String articleLibelle,
                                         BigDecimal quantiteRecue) {
        public static LigneReceptionResponse from(LigneReceptionAchat l) {
            ArticleStock a = l.getLigneCommande().getArticle();
            return new LigneReceptionResponse(l.getId(), l.getReception().getId(), l.getReception().getNumero(),
                    a.getReference() + " — " + a.getDesignation(), l.getQuantiteRecue());
        }
    }
}
