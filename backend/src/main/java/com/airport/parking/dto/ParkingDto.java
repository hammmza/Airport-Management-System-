package com.airport.parking.dto;

import com.airport.parking.entity.ParkingVoiture;
import com.airport.parking.entity.PlaceParking;
import com.airport.parking.entity.ReservationParking;
import com.airport.parking.entity.SessionParking;
import com.airport.parking.entity.TarifParking;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Car parks, spaces, rates, bookings and stays (entry / exit). */
public final class ParkingDto {

    /** Vehicle registration: letters, digits, spaces and dashes (TN plates: "123 TU 4567"). */
    static final String IMMATRICULATION = "^[A-Za-z0-9 -]{4,15}$";

    private ParkingDto() {
    }

    // ---------- car park ----------
    public record ParkingRequest(@NotBlank @Size(max = 10) String code, @NotBlank @Size(max = 100) String nom,
                                 @NotBlank String typeParking, @NotNull @Positive Integer capacite,
                                 Boolean couvert, Boolean actif) {
    }

    /** @param occupation vehicles inside now; places = number of numbered spaces */
    public record ParkingResponse(Long id, String code, String nom, String typeParking, Integer capacite,
                                  Boolean couvert, Boolean actif, long occupation) {
        public static ParkingResponse from(ParkingVoiture p, long occupation) {
            return new ParkingResponse(p.getId(), p.getCode(), p.getNom(), p.getTypeParking().name(),
                    p.getCapacite(), p.getCouvert(), p.getActif(), occupation);
        }
    }

    // ---------- space ----------
    public record PlaceRequest(@NotNull Long parkingId, @NotBlank @Size(max = 10) String numero,
                               String typePlace, Boolean active) {
    }

    public record PlaceResponse(Long id, Long parkingId, String parkingCode, String numero, String libelle,
                                String typePlace, Boolean active) {
        public static PlaceResponse from(PlaceParking p) {
            return new PlaceResponse(p.getId(), p.getParking().getId(), p.getParking().getCode(), p.getNumero(),
                    p.getParking().getCode() + " - " + p.getNumero(), p.getTypePlace().name(), p.getActive());
        }
    }

    // ---------- rate ----------
    public record TarifRequest(@NotNull Long parkingId, @NotBlank @Size(max = 100) String libelle,
                               @NotNull @Min(0) Integer franchiseMinutes,
                               @NotNull @DecimalMin("0") BigDecimal prixHeure,
                               @NotNull @DecimalMin("0") BigDecimal plafondJour,
                               @NotNull LocalDate dateDebut, LocalDate dateFin) {
    }

    public record TarifResponse(Long id, Long parkingId, String parkingCode, String libelle,
                                Integer franchiseMinutes, BigDecimal prixHeure, BigDecimal plafondJour,
                                LocalDate dateDebut, LocalDate dateFin) {
        public static TarifResponse from(TarifParking t) {
            return new TarifResponse(t.getId(), t.getParking().getId(), t.getParking().getCode(), t.getLibelle(),
                    t.getFranchiseMinutes(), t.getPrixHeure(), t.getPlafondJour(), t.getDateDebut(),
                    t.getDateFin());
        }
    }

    // ---------- booking ----------
    public record ReservationRequest(@NotNull Long placeId, @NotBlank @Size(max = 120) String clientNom,
                                     @NotBlank @Email @Size(max = 150) String clientEmail,
                                     @NotBlank @Pattern(regexp = IMMATRICULATION,
                                             message = "Immatriculation invalide") String immatriculation,
                                     @NotNull LocalDateTime debut, @NotNull LocalDateTime fin) {
    }

    public record ReservationResponse(Long id, String reference, Long placeId, String placeLibelle,
                                      String clientNom, String clientEmail, String immatriculation,
                                      LocalDateTime debut, LocalDateTime fin, BigDecimal montantEstime,
                                      String statut) {
        public static ReservationResponse from(ReservationParking r) {
            return new ReservationResponse(r.getId(), r.getReference(), r.getPlace().getId(),
                    r.getPlace().getParking().getCode() + " - " + r.getPlace().getNumero(), r.getClientNom(),
                    r.getClientEmail(), r.getImmatriculation(), r.getDebut(), r.getFin(), r.getMontantEstime(),
                    r.getStatut().name());
        }
    }

    // ---------- stay ----------
    /** Entry: the car park, the registration, and optionally a space or a booking reference. */
    public record EntreeRequest(@NotNull Long parkingId,
                                @NotBlank @Pattern(regexp = IMMATRICULATION,
                                        message = "Immatriculation invalide") String immatriculation,
                                Long placeId, @Size(max = 8) String referenceReservation,
                                LocalDateTime entree) {
    }

    /** Exit: the time (now when empty). */
    public record SortieRequest(LocalDateTime sortie) {
    }

    public record SessionResponse(Long id, String ticket, Long parkingId, String parkingCode, String placeNumero,
                                  String reservationReference, String immatriculation, LocalDateTime entree,
                                  LocalDateTime sortie, BigDecimal montant, String statut) {
        public static SessionResponse from(SessionParking s) {
            return new SessionResponse(s.getId(), s.getTicket(), s.getParking().getId(), s.getParking().getCode(),
                    s.getPlace() != null ? s.getPlace().getNumero() : null,
                    s.getReservation() != null ? s.getReservation().getReference() : null,
                    s.getImmatriculation(), s.getEntree(), s.getSortie(), s.getMontant(), s.getStatut().name());
        }
    }

    /** Fee simulation: GET /api/parking/simulation?parkingId=1&entree=...&sortie=... */
    public record SimulationResponse(Long parkingId, String tarif, long minutes, BigDecimal montant) {
    }
}
