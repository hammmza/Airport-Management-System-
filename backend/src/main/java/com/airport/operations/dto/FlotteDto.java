package com.airport.operations.dto;

import com.airport.operations.entity.Avion;
import com.airport.operations.entity.CompagnieAerienne;
import com.airport.operations.entity.ModeleAvion;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Requests and responses of the fleet: airlines, aircraft types, aircraft. */
public final class FlotteDto {

    private FlotteDto() {
    }

    // ---------- airline ----------
    public record CompagnieRequest(
            @NotBlank @Pattern(regexp = "^[A-Z0-9]{2,3}$", message = "2 ou 3 lettres ou chiffres en majuscules")
            String codeIata,
            @Pattern(regexp = "^([A-Z]{3,4})?$", message = "3 ou 4 lettres en majuscules")
            String codeOaci,
            @NotBlank @Size(max = 100) String nom,
            @Size(max = 60) String pays,
            Boolean actif) {
    }

    public record CompagnieResponse(Long id, String codeIata, String codeOaci, String nom, String pays,
                                    Boolean actif) {
        public static CompagnieResponse from(CompagnieAerienne c) {
            return new CompagnieResponse(c.getId(), c.getCodeIata(), c.getCodeOaci(), c.getNom(), c.getPays(),
                    c.getActif());
        }
    }

    // ---------- aircraft type ----------
    public record ModeleRequest(
            @NotBlank @Size(max = 10) String code,
            @NotBlank @Size(max = 60) String constructeur,
            @NotBlank @Size(max = 60) String designation,
            @NotNull @Min(0) Integer capaciteEconomique,
            @NotNull @Min(0) Integer capaciteAffaires,
            @Positive Integer autonomieKm) {
    }

    public record ModeleResponse(Long id, String code, String constructeur, String designation,
                                 Integer capaciteEconomique, Integer capaciteAffaires, Integer capaciteTotale,
                                 Integer autonomieKm) {
        public static ModeleResponse from(ModeleAvion m) {
            return new ModeleResponse(m.getId(), m.getCode(), m.getConstructeur(), m.getDesignation(),
                    m.getCapaciteEconomique(), m.getCapaciteAffaires(), m.capaciteTotale(), m.getAutonomieKm());
        }
    }

    // ---------- aircraft ----------
    public record AvionRequest(
            @NotBlank @Pattern(regexp = "^[A-Z0-9]{1,2}-?[A-Z0-9]{2,6}$", message = "Immatriculation invalide (ex. TS-IMW)")
            String immatriculation,
            @NotNull Long modeleId,
            @NotNull Long compagnieId,
            LocalDate dateMiseService,
            String statut) {
    }

    public record AvionResponse(Long id, String immatriculation, Long modeleId, String modeleCode,
                                Integer capacite, Long compagnieId, String compagnieNom,
                                LocalDate dateMiseService, String statut) {
        public static AvionResponse from(Avion a) {
            return new AvionResponse(a.getId(), a.getImmatriculation(), a.getModele().getId(),
                    a.getModele().getCode(), a.getModele().capaciteTotale(), a.getCompagnie().getId(),
                    a.getCompagnie().getNom(), a.getDateMiseService(), a.getStatut().name());
        }
    }
}
