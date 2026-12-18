package com.airport.fret.dto;

import com.airport.fret.entity.ExpeditionFret;
import com.airport.fret.entity.HistoriqueFret;
import com.airport.fret.entity.TacheFret;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Freight shipments, their tracking history and tasks. */
public final class FretDto {

    private FretDto() {
    }

    public record ExpeditionRequest(
            @NotBlank @Pattern(regexp = "^[0-9]{3}-[0-9]{8}$", message = "Format LTA : 199-12345678")
            String numeroLta,
            @NotNull Long compagnieId, Long volId, @NotBlank @Size(max = 150) String expediteur,
            @NotBlank @Size(max = 150) String destinataire, @NotBlank @Size(max = 60) String origine,
            @NotBlank @Size(max = 60) String destination, @NotBlank String nature,
            @NotNull @Positive Integer nombreColis, @NotNull @DecimalMin("0.01") BigDecimal poidsKg,
            @DecimalMin("0.001") BigDecimal volumeM3, Boolean declarationDangereuse,
            @Size(max = 300) String commentaire) {
    }

    public record ExpeditionResponse(Long id, String numeroLta, Long compagnieId, String compagnieNom, Long volId,
                                     String volNumero, String expediteur, String destinataire, String origine,
                                     String destination, String nature, Integer nombreColis, BigDecimal poidsKg,
                                     BigDecimal volumeM3, Boolean declarationDangereuse, String statut,
                                     LocalDateTime dateReception, String commentaire) {
        public static ExpeditionResponse from(ExpeditionFret e) {
            return new ExpeditionResponse(e.getId(), e.getNumeroLta(), e.getCompagnie().getId(),
                    e.getCompagnie().getNom(), e.getVol() != null ? e.getVol().getId() : null,
                    e.getVol() != null ? e.getVol().getNumeroVol() : null, e.getExpediteur(), e.getDestinataire(),
                    e.getOrigine(), e.getDestination(), e.getNature().name(), e.getNombreColis(), e.getPoidsKg(),
                    e.getVolumeM3(), e.getDeclarationDangereuse(), e.getStatut().name(), e.getDateReception(),
                    e.getCommentaire());
        }
    }

    /** Status change of a shipment: new status, where, and why (mandatory to block). */
    public record StatutRequest(@NotBlank String statut, @Size(max = 100) String lieu,
                                @Size(max = 300) String commentaire) {
    }

    public record HistoriqueResponse(Long id, Long expeditionId, String numeroLta, String ancienStatut,
                                     String nouveauStatut, LocalDateTime dateHeure, String lieu, String commentaire,
                                     String auteur) {
        public static HistoriqueResponse from(HistoriqueFret h) {
            return new HistoriqueResponse(h.getId(), h.getExpedition().getId(), h.getExpedition().getNumeroLta(),
                    h.getAncienStatut() != null ? h.getAncienStatut().name() : null, h.getNouveauStatut().name(),
                    h.getDateHeure(), h.getLieu(), h.getCommentaire(), h.getAuteur());
        }
    }

    public record TacheRequest(@NotNull Long expeditionId, @NotBlank String typeTache,
                               @Size(max = 150) String assigneA, LocalDateTime echeance,
                               @Size(max = 300) String commentaire) {
    }

    public record TacheResponse(Long id, Long expeditionId, String numeroLta, String typeTache, String assigneA,
                                LocalDateTime echeance, String statut, String commentaire) {
        public static TacheResponse from(TacheFret t) {
            return new TacheResponse(t.getId(), t.getExpedition().getId(), t.getExpedition().getNumeroLta(),
                    t.getTypeTache().name(), t.getAssigneA(), t.getEcheance(), t.getStatut().name(),
                    t.getCommentaire());
        }
    }
}
