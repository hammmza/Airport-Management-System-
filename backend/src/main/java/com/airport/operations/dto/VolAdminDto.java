package com.airport.operations.dto;

import com.airport.operations.entity.MouvementVol;
import com.airport.operations.entity.Vol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * Flights as seen by operations (create, edit, status). The passenger module keeps
 * its own read-only shape (VolResponse, GET /api/vols), which does not change.
 */
public final class VolAdminDto {

    private VolAdminDto() {
    }

    public record Request(
            @NotBlank @Pattern(regexp = "^[A-Z0-9]{2}[0-9]{1,4}[A-Z]?$", message = "Format attendu : TU712")
            String numeroVol,
            @NotNull Long compagnieId,
            Long avionId,
            @NotBlank @Size(max = 60) String aeroportDepart,
            @NotBlank @Size(max = 60) String aeroportArrivee,
            @NotNull LocalDateTime dateHeureDepart,
            @NotNull LocalDateTime dateHeureArrivee,
            @NotNull @Positive Integer capacite) {
    }

    /**
     * @param porteCode gate of the latest gate assignment (null if none)
     * @param reservations number of passenger reservations (from the passenger module)
     */
    public record Response(Long id, String numeroVol, Long compagnieId, String compagnieCode, String compagnieNom,
                           Long avionId, String avionImmatriculation, String aeroportDepart,
                           String aeroportArrivee, LocalDateTime dateHeureDepart, LocalDateTime dateHeureArrivee,
                           LocalDateTime dateHeureDepartReelle, LocalDateTime dateHeureArriveeReelle,
                           Integer capacite, String statut, String porteCode, long reservations) {

        public static Response from(Vol v, String porteCode, long reservations) {
            return new Response(v.getId(), v.getNumeroVol(), v.getCompagnie().getId(),
                    v.getCompagnie().getCodeIata(), v.getCompagnie().getNom(),
                    v.getAvion() != null ? v.getAvion().getId() : null,
                    v.getAvion() != null ? v.getAvion().getImmatriculation() : null,
                    v.getAeroportDepart(), v.getAeroportArrivee(), v.getDateHeureDepart(),
                    v.getDateHeureArrivee(), v.getDateHeureDepartReelle(), v.getDateHeureArriveeReelle(),
                    v.getCapacite(), v.getStatut().name(), porteCode, reservations);
        }
    }

    public record MouvementResponse(Long id, Long volId, String volNumero, String typeMouvement,
                                    String ancienStatut, String nouveauStatut, LocalDateTime dateHeure,
                                    String commentaire, String auteur) {
        public static MouvementResponse from(MouvementVol m) {
            return new MouvementResponse(m.getId(), m.getVol().getId(), m.getVol().getNumeroVol(),
                    m.getTypeMouvement().name(),
                    m.getAncienStatut() != null ? m.getAncienStatut().name() : null,
                    m.getNouveauStatut() != null ? m.getNouveauStatut().name() : null,
                    m.getDateHeure(), m.getCommentaire(), m.getAuteur());
        }
    }
}
