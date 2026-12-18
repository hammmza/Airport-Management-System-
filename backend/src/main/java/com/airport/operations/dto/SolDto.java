package com.airport.operations.dto;

import com.airport.operations.entity.ControleEscale;
import com.airport.operations.entity.EnginPiste;
import com.airport.operations.entity.EscaleAvion;
import com.airport.operations.entity.MembreEquipage;
import com.airport.operations.entity.SocieteHandling;
import com.airport.operations.entity.TacheSol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/** Ground handling, crews and turnarounds. */
public final class SolDto {

    private SolDto() {
    }

    // ---------- handling company ----------
    public record SocieteRequest(@NotBlank @Size(max = 10) String code, @NotBlank @Size(max = 100) String nom,
                                 @Size(max = 20) String telephone, @Email @Size(max = 150) String email,
                                 Boolean actif) {
    }

    public record SocieteResponse(Long id, String code, String nom, String telephone, String email,
                                  Boolean actif) {
        public static SocieteResponse from(SocieteHandling s) {
            return new SocieteResponse(s.getId(), s.getCode(), s.getNom(), s.getTelephone(), s.getEmail(),
                    s.getActif());
        }
    }

    // ---------- apron vehicle ----------
    public record EnginRequest(@NotBlank @Size(max = 10) String code, @NotBlank String typeEngin,
                               Long societeId, String statut) {
    }

    public record EnginResponse(Long id, String code, String typeEngin, Long societeId, String societeNom,
                                String statut) {
        public static EnginResponse from(EnginPiste e) {
            return new EnginResponse(e.getId(), e.getCode(), e.getTypeEngin().name(),
                    e.getSociete() != null ? e.getSociete().getId() : null,
                    e.getSociete() != null ? e.getSociete().getNom() : null, e.getStatut().name());
        }
    }

    // ---------- crew member ----------
    public record MembreRequest(@NotBlank @Size(max = 20) String matricule, @NotBlank @Size(max = 80) String nom,
                                @NotBlank @Size(max = 80) String prenom, @NotBlank String fonction,
                                @NotNull Long compagnieId, @Size(max = 30) String numeroLicence, Boolean actif) {
    }

    public record MembreResponse(Long id, String matricule, String nom, String prenom, String nomComplet,
                                 String fonction, Long compagnieId, String compagnieNom, String numeroLicence,
                                 Boolean actif) {
        public static MembreResponse from(MembreEquipage m) {
            return new MembreResponse(m.getId(), m.getMatricule(), m.getNom(), m.getPrenom(),
                    m.getPrenom() + " " + m.getNom(), m.getFonction().name(), m.getCompagnie().getId(),
                    m.getCompagnie().getNom(), m.getNumeroLicence(), m.getActif());
        }
    }

    // ---------- turnaround ----------
    public record EscaleRequest(@NotNull Long avionId, Long volArriveeId, Long volDepartId, Long posteId,
                                @NotNull LocalDateTime arriveePrevue, @NotNull LocalDateTime departPrevu) {
    }

    public record EscaleResponse(Long id, String libelle, Long avionId, String avionImmatriculation,
                                 Long volArriveeId, String volArriveeNumero, Long volDepartId,
                                 String volDepartNumero, Long posteId, String posteCode,
                                 LocalDateTime arriveePrevue, LocalDateTime departPrevu, String statut) {
        public static EscaleResponse from(EscaleAvion e) {
            String arrivee = e.getVolArrivee() != null ? e.getVolArrivee().getNumeroVol() : null;
            String depart = e.getVolDepart() != null ? e.getVolDepart().getNumeroVol() : null;
            String libelle = e.getAvion().getImmatriculation() + " ("
                    + (arrivee != null ? arrivee : "—") + " → " + (depart != null ? depart : "—") + ")";
            return new EscaleResponse(e.getId(), libelle, e.getAvion().getId(), e.getAvion().getImmatriculation(),
                    e.getVolArrivee() != null ? e.getVolArrivee().getId() : null, arrivee,
                    e.getVolDepart() != null ? e.getVolDepart().getId() : null, depart,
                    e.getPoste() != null ? e.getPoste().getId() : null,
                    e.getPoste() != null ? e.getPoste().getCode() : null,
                    e.getArriveePrevue(), e.getDepartPrevu(), e.getStatut().name());
        }
    }

    // ---------- turnaround check ----------
    public record ControleRequest(@NotNull Long escaleId, @NotBlank String typeControle, @NotBlank String resultat,
                                  @Size(max = 500) String commentaire, @NotNull LocalDateTime dateControle,
                                  @NotBlank @Size(max = 100) String controleur) {
    }

    public record ControleResponse(Long id, Long escaleId, String avionImmatriculation, String typeControle,
                                   String resultat, String commentaire, LocalDateTime dateControle,
                                   String controleur) {
        public static ControleResponse from(ControleEscale c) {
            return new ControleResponse(c.getId(), c.getEscale().getId(),
                    c.getEscale().getAvion().getImmatriculation(), c.getTypeControle().name(),
                    c.getResultat().name(), c.getCommentaire(), c.getDateControle(), c.getControleur());
        }
    }

    // ---------- ground task ----------
    public record TacheRequest(@NotNull Long escaleId, @NotNull Long societeId, Long enginId,
                               @NotBlank String typeTache, @NotNull LocalDateTime debutPrevu,
                               @NotNull LocalDateTime finPrevue) {
    }

    public record TacheResponse(Long id, Long escaleId, String avionImmatriculation, Long societeId,
                                String societeNom, Long enginId, String enginCode, String typeTache,
                                LocalDateTime debutPrevu, LocalDateTime finPrevue, String statut) {
        public static TacheResponse from(TacheSol t) {
            return new TacheResponse(t.getId(), t.getEscale().getId(),
                    t.getEscale().getAvion().getImmatriculation(), t.getSociete().getId(), t.getSociete().getNom(),
                    t.getEngin() != null ? t.getEngin().getId() : null,
                    t.getEngin() != null ? t.getEngin().getCode() : null, t.getTypeTache().name(),
                    t.getDebutPrevu(), t.getFinPrevue(), t.getStatut().name());
        }
    }
}
