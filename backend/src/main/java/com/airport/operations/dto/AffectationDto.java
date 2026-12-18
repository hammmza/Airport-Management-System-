package com.airport.operations.dto;

import com.airport.operations.entity.AffectationHangar;
import com.airport.operations.entity.AffectationStationnement;
import com.airport.operations.entity.CreneauVol;
import com.airport.operations.entity.EquipageVol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * Time-slot assignments. Gates, check-in counters and carousels share the same shape
 * (flight + resource + optional period): when debut/fin are empty, the service computes
 * the usual window from the flight times.
 */
public final class AffectationDto {

    private AffectationDto() {
    }

    // ---------- gate / counter / carousel ----------
    public record VolRessourceRequest(@NotNull Long volId, @NotNull Long ressourceId,
                                      LocalDateTime debut, LocalDateTime fin) {
    }

    public record VolRessourceResponse(Long id, Long volId, String volNumero, LocalDateTime volDepart,
                                       Long ressourceId, String ressourceCode, LocalDateTime debut,
                                       LocalDateTime fin) {
    }

    // ---------- aircraft stand ----------
    public record StationnementRequest(@NotNull Long posteId, @NotNull Long avionId, Long volId,
                                       @NotNull LocalDateTime debut, @NotNull LocalDateTime fin) {
    }

    public record StationnementResponse(Long id, Long posteId, String posteCode, Long avionId,
                                        String avionImmatriculation, Long volId, String volNumero,
                                        LocalDateTime debut, LocalDateTime fin) {
        public static StationnementResponse from(AffectationStationnement a) {
            return new StationnementResponse(a.getId(), a.getPoste().getId(), a.getPoste().getCode(),
                    a.getAvion().getId(), a.getAvion().getImmatriculation(),
                    a.getVol() != null ? a.getVol().getId() : null,
                    a.getVol() != null ? a.getVol().getNumeroVol() : null, a.getDebut(), a.getFin());
        }
    }

    // ---------- hangar ----------
    public record HangarRequest(@NotNull Long hangarId, @NotNull Long avionId, @NotNull LocalDateTime debut,
                                @NotNull LocalDateTime fin, @Size(max = 150) String motif) {
    }

    public record HangarResponse(Long id, Long hangarId, String hangarCode, Long avionId,
                                 String avionImmatriculation, LocalDateTime debut, LocalDateTime fin,
                                 String motif) {
        public static HangarResponse from(AffectationHangar a) {
            return new HangarResponse(a.getId(), a.getHangar().getId(), a.getHangar().getCode(),
                    a.getAvion().getId(), a.getAvion().getImmatriculation(), a.getDebut(), a.getFin(),
                    a.getMotif());
        }
    }

    // ---------- runway slot ----------
    public record CreneauRequest(@NotNull Long volId, @NotNull Long pisteId, @NotBlank String typeMouvement,
                                 LocalDateTime debut, LocalDateTime fin) {
    }

    public record CreneauResponse(Long id, Long volId, String volNumero, Long pisteId, String pisteCode,
                                  String typeMouvement, LocalDateTime debut, LocalDateTime fin) {
        public static CreneauResponse from(CreneauVol c) {
            return new CreneauResponse(c.getId(), c.getVol().getId(), c.getVol().getNumeroVol(),
                    c.getPiste().getId(), c.getPiste().getCode(), c.getTypeMouvement().name(), c.getDebut(),
                    c.getFin());
        }
    }

    // ---------- crew on a flight ----------
    public record EquipageRequest(@NotNull Long volId, @NotNull Long membreId) {
    }

    public record EquipageResponse(Long id, Long volId, String volNumero, LocalDateTime volDepart, Long membreId,
                                   String membreNom, String fonction) {
        public static EquipageResponse from(EquipageVol e) {
            return new EquipageResponse(e.getId(), e.getVol().getId(), e.getVol().getNumeroVol(),
                    e.getVol().getDateHeureDepart(), e.getMembre().getId(),
                    e.getMembre().getPrenom() + " " + e.getMembre().getNom(), e.getMembre().getFonction().name());
        }
    }
}
