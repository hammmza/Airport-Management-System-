package com.airport.operations.dto;

import com.airport.operations.entity.CarrouselBagage;
import com.airport.operations.entity.ComptoirEnregistrement;
import com.airport.operations.entity.Hangar;
import com.airport.operations.entity.Piste;
import com.airport.operations.entity.PorteEmbarquement;
import com.airport.operations.entity.PosteStationnement;
import com.airport.operations.entity.Terminal;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Requests and responses of the airport infrastructure. */
public final class InfrastructureDto {

    private InfrastructureDto() {
    }

    // ---------- terminal ----------
    public record TerminalRequest(@NotBlank @Size(max = 10) String code, @NotBlank @Size(max = 80) String nom,
                                  @Positive Integer capacitePassagersHeure, Boolean actif) {
    }

    public record TerminalResponse(Long id, String code, String nom, Integer capacitePassagersHeure,
                                   Boolean actif) {
        public static TerminalResponse from(Terminal t) {
            return new TerminalResponse(t.getId(), t.getCode(), t.getNom(), t.getCapacitePassagersHeure(),
                    t.getActif());
        }
    }

    // ---------- gate ----------
    public record PorteRequest(@NotBlank @Size(max = 10) String code, @NotNull Long terminalId,
                               String typePorte, String statut) {
    }

    public record PorteResponse(Long id, String code, Long terminalId, String terminalCode, String typePorte,
                                String statut) {
        public static PorteResponse from(PorteEmbarquement p) {
            return new PorteResponse(p.getId(), p.getCode(), p.getTerminal().getId(), p.getTerminal().getCode(),
                    p.getTypePorte().name(), p.getStatut().name());
        }
    }

    // ---------- runway ----------
    public record PisteRequest(@NotBlank @Size(max = 10) String code, @NotNull @Positive Integer longueurM,
                               @NotNull @Positive Integer largeurM, @Size(max = 30) String revetement,
                               String statut) {
    }

    public record PisteResponse(Long id, String code, Integer longueurM, Integer largeurM, String revetement,
                                String statut) {
        public static PisteResponse from(Piste p) {
            return new PisteResponse(p.getId(), p.getCode(), p.getLongueurM(), p.getLargeurM(), p.getRevetement(),
                    p.getStatut().name());
        }
    }

    // ---------- aircraft stand ----------
    public record PosteRequest(@NotBlank @Size(max = 10) String code, Long terminalId, String typePoste,
                               String statut) {
    }

    public record PosteResponse(Long id, String code, Long terminalId, String terminalCode, String typePoste,
                                String statut) {
        public static PosteResponse from(PosteStationnement p) {
            return new PosteResponse(p.getId(), p.getCode(),
                    p.getTerminal() != null ? p.getTerminal().getId() : null,
                    p.getTerminal() != null ? p.getTerminal().getCode() : null,
                    p.getTypePoste().name(), p.getStatut().name());
        }
    }

    // ---------- hangar ----------
    public record HangarRequest(@NotBlank @Size(max = 10) String code, @NotBlank @Size(max = 80) String nom,
                                @NotNull @Positive Integer capaciteAvions, String statut) {
    }

    public record HangarResponse(Long id, String code, String nom, Integer capaciteAvions, String statut) {
        public static HangarResponse from(Hangar h) {
            return new HangarResponse(h.getId(), h.getCode(), h.getNom(), h.getCapaciteAvions(),
                    h.getStatut().name());
        }
    }

    // ---------- check-in counter and baggage carousel (same shape) ----------
    public record EquipementTerminalRequest(@NotBlank @Size(max = 10) String code, @NotNull Long terminalId,
                                            String statut) {
    }

    public record EquipementTerminalResponse(Long id, String code, Long terminalId, String terminalCode,
                                             String statut) {
        public static EquipementTerminalResponse from(ComptoirEnregistrement c) {
            return new EquipementTerminalResponse(c.getId(), c.getCode(), c.getTerminal().getId(),
                    c.getTerminal().getCode(), c.getStatut().name());
        }

        public static EquipementTerminalResponse from(CarrouselBagage c) {
            return new EquipementTerminalResponse(c.getId(), c.getCode(), c.getTerminal().getId(),
                    c.getTerminal().getCode(), c.getStatut().name());
        }
    }
}
