package com.airport.facturation.dto;

import com.airport.facturation.entity.AvoirFacture;
import com.airport.facturation.entity.BailCommercial;
import com.airport.facturation.entity.BaremeTarifaire;
import com.airport.facturation.entity.ClientFacturation;
import com.airport.facturation.entity.ContratCommercial;
import com.airport.facturation.entity.Facture;
import com.airport.facturation.entity.LigneFacture;
import com.airport.facturation.entity.LocalCommercial;
import com.airport.facturation.entity.PrestationFacturable;
import com.airport.facturation.entity.RapportVentesLocataire;
import com.airport.facturation.entity.ReglementFacture;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Requests and responses of the billing module (customers, contracts, invoices, payments, credit notes). */
public final class FacturationDto {

    private FacturationDto() {
    }

    // ---------- commercial unit ----------
    public record LocalRequest(@NotBlank @Size(max = 10) String code, @NotBlank @Size(max = 100) String designation,
                               Long terminalId, @NotBlank String typeLocal,
                               @NotNull @DecimalMin("0.01") BigDecimal surfaceM2, String statut) {
    }

    public record LocalResponse(Long id, String code, String designation, Long terminalId, String terminalCode,
                                String typeLocal, BigDecimal surfaceM2, String statut) {
        public static LocalResponse from(LocalCommercial l) {
            return new LocalResponse(l.getId(), l.getCode(), l.getDesignation(),
                    l.getTerminal() != null ? l.getTerminal().getId() : null,
                    l.getTerminal() != null ? l.getTerminal().getCode() : null, l.getTypeLocal().name(),
                    l.getSurfaceM2(), l.getStatut().name());
        }
    }

    // ---------- customer ----------
    public record ClientRequest(@NotBlank @Size(max = 15) String code, @NotBlank @Size(max = 150) String raisonSociale,
                                @NotBlank String typeClient, @Size(max = 30) String matriculeFiscal,
                                @Email @Size(max = 150) String email, @Size(max = 20) String telephone,
                                @Size(max = 250) String adresse, Long compagnieId, Boolean actif) {
    }

    public record ClientResponse(Long id, String code, String raisonSociale, String libelle, String typeClient,
                                 String matriculeFiscal, String email, String telephone, String adresse,
                                 Long compagnieId, Boolean actif) {
        public static ClientResponse from(ClientFacturation c) {
            return new ClientResponse(c.getId(), c.getCode(), c.getRaisonSociale(),
                    c.getCode() + " — " + c.getRaisonSociale(), c.getTypeClient().name(), c.getMatriculeFiscal(),
                    c.getEmail(), c.getTelephone(), c.getAdresse(),
                    c.getCompagnie() != null ? c.getCompagnie().getId() : null, c.getActif());
        }
    }

    // ---------- price list ----------
    public record BaremeRequest(@NotBlank @Size(max = 20) String code, @NotBlank @Size(max = 150) String libelle,
                                @NotBlank String categorie, @NotBlank String unite,
                                @NotNull @DecimalMin("0") BigDecimal prixUnitaire,
                                @NotNull @DecimalMin("0") @DecimalMax("100") BigDecimal tauxTva, Boolean actif) {
    }

    public record BaremeResponse(Long id, String code, String libelle, String categorie, String unite,
                                 BigDecimal prixUnitaire, BigDecimal tauxTva, Boolean actif) {
        public static BaremeResponse from(BaremeTarifaire b) {
            return new BaremeResponse(b.getId(), b.getCode(), b.getLibelle(), b.getCategorie().name(),
                    b.getUnite().name(), b.getPrixUnitaire(), b.getTauxTva(), b.getActif());
        }
    }

    // ---------- contract and lease ----------
    public record ContratRequest(@NotBlank @Size(max = 20) String reference, @NotNull Long clientId,
                                 @NotBlank @Size(max = 200) String objet, @NotNull LocalDate dateDebut,
                                 LocalDate dateFin, @DecimalMin("0") BigDecimal montantMensuel, String statut,
                                 @Size(max = 1000) String conditions) {
    }

    public record ContratResponse(Long id, String reference, Long clientId, String clientNom, String objet,
                                  LocalDate dateDebut, LocalDate dateFin, BigDecimal montantMensuel, String statut,
                                  String conditions) {
        public static ContratResponse from(ContratCommercial c) {
            return new ContratResponse(c.getId(), c.getReference(), c.getClient().getId(),
                    c.getClient().getRaisonSociale(), c.getObjet(), c.getDateDebut(), c.getDateFin(),
                    c.getMontantMensuel(), c.getStatut().name(), c.getConditions());
        }
    }

    public record BailRequest(@NotNull Long contratId, @NotNull Long localId, @NotNull LocalDate dateDebut,
                              @NotNull LocalDate dateFin, @NotNull @DecimalMin("0") BigDecimal loyerMensuel,
                              @DecimalMin("0") BigDecimal chargesMensuelles,
                              @DecimalMin("0") @DecimalMax("100") BigDecimal pourcentageCa,
                              @DecimalMin("0") BigDecimal depotGarantie) {
    }

    public record BailResponse(Long id, String libelle, Long contratId, String contratReference, String clientNom,
                               Long localId, String localCode, LocalDate dateDebut, LocalDate dateFin,
                               BigDecimal loyerMensuel, BigDecimal chargesMensuelles, BigDecimal pourcentageCa,
                               BigDecimal depotGarantie) {
        public static BailResponse from(BailCommercial b) {
            return new BailResponse(b.getId(), b.getLocal().getCode() + " — " + b.getContrat().getClient()
                    .getRaisonSociale(), b.getContrat().getId(), b.getContrat().getReference(),
                    b.getContrat().getClient().getRaisonSociale(), b.getLocal().getId(), b.getLocal().getCode(),
                    b.getDateDebut(), b.getDateFin(), b.getLoyerMensuel(), b.getChargesMensuelles(),
                    b.getPourcentageCa(), b.getDepotGarantie());
        }
    }

    // ---------- billable service ----------
    public record PrestationRequest(@NotNull Long clientId, @NotNull Long baremeId, Long volId,
                                    @NotNull LocalDate datePrestation, @NotNull @DecimalMin("0.001") BigDecimal quantite,
                                    @Size(max = 200) String description) {
    }

    public record PrestationResponse(Long id, Long clientId, String clientNom, Long baremeId, String baremeLibelle,
                                     Long volId, String volNumero, LocalDate datePrestation, BigDecimal quantite,
                                     BigDecimal montantHt, String description, Long factureId, String statut) {
        public static PrestationResponse from(PrestationFacturable p) {
            return new PrestationResponse(p.getId(), p.getClient().getId(), p.getClient().getRaisonSociale(),
                    p.getBareme().getId(), p.getBareme().getLibelle(),
                    p.getVol() != null ? p.getVol().getId() : null,
                    p.getVol() != null ? p.getVol().getNumeroVol() : null, p.getDatePrestation(), p.getQuantite(),
                    p.getQuantite().multiply(p.getBareme().getPrixUnitaire()).setScale(3,
                            java.math.RoundingMode.HALF_UP),
                    p.getDescription(), p.getFacture() != null ? p.getFacture().getId() : null, p.getStatut().name());
        }
    }

    // ---------- invoice ----------
    public record FactureRequest(@NotNull Long clientId, Long contratId, @NotNull LocalDate dateEmission,
                                 @NotNull LocalDate dateEcheance, @Size(max = 300) String commentaire) {
    }

    public record FactureResponse(Long id, String numero, String libelle, Long clientId, String clientNom,
                                  Long contratId, LocalDate dateEmission, LocalDate dateEcheance, String statut,
                                  BigDecimal totalHt, BigDecimal totalTva, BigDecimal totalTtc,
                                  BigDecimal totalAvoirs, BigDecimal montantRegle, BigDecimal resteDu,
                                  String commentaire) {
        public static FactureResponse from(Facture f) {
            String libelle = (f.getNumero() != null ? f.getNumero() : "Brouillon #" + f.getId()) + " — "
                    + f.getClient().getRaisonSociale();
            return new FactureResponse(f.getId(), f.getNumero(), libelle, f.getClient().getId(),
                    f.getClient().getRaisonSociale(), f.getContrat() != null ? f.getContrat().getId() : null,
                    f.getDateEmission(), f.getDateEcheance(), f.getStatut().name(), f.getTotalHt(), f.getTotalTva(),
                    f.getTotalTtc(), f.getTotalAvoirs(), f.getMontantRegle(), f.resteDu(), f.getCommentaire());
        }
    }

    /** POST /api/facturation/factures/generation : one draft invoice with the client's pending services. */
    public record GenerationRequest(@NotNull Long clientId) {
    }

    public record LigneRequest(@NotNull Long factureId, @NotBlank @Size(max = 200) String designation,
                               @NotNull @DecimalMin("0.001") BigDecimal quantite,
                               @DecimalMin("0") BigDecimal prixUnitaire,
                               @DecimalMin("0") @DecimalMax("100") BigDecimal tauxTva, Long baremeId) {
    }

    public record LigneResponse(Long id, Long factureId, String designation, BigDecimal quantite,
                                BigDecimal prixUnitaire, BigDecimal tauxTva, BigDecimal montantHt,
                                BigDecimal montantTva, BigDecimal montantTtc, Long baremeId) {
        public static LigneResponse from(LigneFacture l) {
            return new LigneResponse(l.getId(), l.getFacture().getId(), l.getDesignation(), l.getQuantite(),
                    l.getPrixUnitaire(), l.getTauxTva(), l.getMontantHt(), l.getMontantTva(), l.getMontantTtc(),
                    l.getBareme() != null ? l.getBareme().getId() : null);
        }
    }

    public record ReglementRequest(@NotNull Long factureId, @NotBlank @Size(max = 40) String reference,
                                   @NotNull LocalDate dateReglement, @NotNull @DecimalMin("0.001") BigDecimal montant,
                                   @NotBlank String modeReglement) {
    }

    public record ReglementResponse(Long id, Long factureId, String factureNumero, String clientNom,
                                    String reference, LocalDate dateReglement, BigDecimal montant,
                                    String modeReglement) {
        public static ReglementResponse from(ReglementFacture r) {
            return new ReglementResponse(r.getId(), r.getFacture().getId(), r.getFacture().getNumero(),
                    r.getFacture().getClient().getRaisonSociale(), r.getReference(), r.getDateReglement(),
                    r.getMontant(), r.getModeReglement().name());
        }
    }

    public record AvoirRequest(@NotNull Long factureId, @NotBlank @Size(max = 300) String motif,
                               @NotNull @DecimalMin("0.001") BigDecimal montantHt,
                               @NotNull @DecimalMin("0") @DecimalMax("100") BigDecimal tauxTva,
                               LocalDate dateAvoir) {
    }

    public record AvoirResponse(Long id, String numero, Long factureId, String factureNumero, String clientNom,
                                LocalDate dateAvoir, String motif, BigDecimal montantHt, BigDecimal tauxTva,
                                BigDecimal montantTva, BigDecimal montantTtc) {
        public static AvoirResponse from(AvoirFacture a) {
            return new AvoirResponse(a.getId(), a.getNumero(), a.getFacture().getId(), a.getFacture().getNumero(),
                    a.getFacture().getClient().getRaisonSociale(), a.getDateAvoir(), a.getMotif(), a.getMontantHt(),
                    a.getTauxTva(), a.getMontantTva(), a.getMontantTtc());
        }
    }

    // ---------- tenant sales report ----------
    public record RapportRequest(@NotNull Long bailId, @NotNull LocalDate periode,
                                 @NotNull @DecimalMin("0") BigDecimal chiffreAffaires, LocalDate dateDeclaration) {
    }

    public record RapportResponse(Long id, Long bailId, String bailLibelle, LocalDate periode,
                                  BigDecimal chiffreAffaires, BigDecimal pourcentageCa, BigDecimal redevanceCalculee,
                                  LocalDate dateDeclaration, Long factureId, String factureLibelle) {
        public static RapportResponse from(RapportVentesLocataire r) {
            BailCommercial b = r.getBail();
            Facture f = r.getFacture();
            return new RapportResponse(r.getId(), b.getId(),
                    b.getLocal().getCode() + " — " + b.getContrat().getClient().getRaisonSociale(), r.getPeriode(),
                    r.getChiffreAffaires(), b.getPourcentageCa(), r.getRedevanceCalculee(), r.getDateDeclaration(),
                    f != null ? f.getId() : null,
                    f != null ? (f.getNumero() != null ? f.getNumero() : "Brouillon #" + f.getId()) : null);
        }
    }
}
