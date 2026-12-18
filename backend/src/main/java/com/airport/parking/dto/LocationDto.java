package com.airport.parking.dto;

import com.airport.parking.entity.ClientLocation;
import com.airport.parking.entity.ReservationLocation;
import com.airport.parking.entity.VehiculeLocation;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Car rental: customers, cars, rentals. */
public final class LocationDto {

    private LocationDto() {
    }

    public record ClientRequest(@NotBlank @Size(max = 80) String nom, @NotBlank @Size(max = 80) String prenom,
                                @NotBlank @Email @Size(max = 150) String email, @Size(max = 20) String telephone,
                                @NotBlank @Size(max = 30) String numeroPermis,
                                @NotNull @PastOrPresent LocalDate datePermis) {
    }

    public record ClientResponse(Long id, String nom, String prenom, String nomComplet, String email,
                                 String telephone, String numeroPermis, LocalDate datePermis) {
        public static ClientResponse from(ClientLocation c) {
            return new ClientResponse(c.getId(), c.getNom(), c.getPrenom(), c.getPrenom() + " " + c.getNom(),
                    c.getEmail(), c.getTelephone(), c.getNumeroPermis(), c.getDatePermis());
        }
    }

    public record VehiculeRequest(@NotBlank @Size(max = 15) String immatriculation,
                                  @NotBlank @Size(max = 40) String marque, @NotBlank @Size(max = 40) String modele,
                                  @NotBlank String categorie, @NotNull @DecimalMin("0.001") BigDecimal tarifJour,
                                  @Min(0) Integer kilometrage, String statut) {
    }

    public record VehiculeResponse(Long id, String immatriculation, String marque, String modele, String libelle,
                                   String categorie, BigDecimal tarifJour, Integer kilometrage, String statut) {
        public static VehiculeResponse from(VehiculeLocation v) {
            return new VehiculeResponse(v.getId(), v.getImmatriculation(), v.getMarque(), v.getModele(),
                    v.getMarque() + " " + v.getModele() + " (" + v.getImmatriculation() + ")",
                    v.getCategorie().name(), v.getTarifJour(), v.getKilometrage(), v.getStatut().name());
        }
    }

    public record ReservationRequest(@NotNull Long clientId, @NotNull Long vehiculeId,
                                     @NotNull LocalDateTime debut, @NotNull LocalDateTime fin) {
    }

    public record ReservationResponse(Long id, String reference, Long clientId, String clientNom, Long vehiculeId,
                                      String vehiculeLibelle, LocalDateTime debut, LocalDateTime fin,
                                      BigDecimal montant, String statut) {
        public static ReservationResponse from(ReservationLocation r) {
            VehiculeLocation v = r.getVehicule();
            return new ReservationResponse(r.getId(), r.getReference(), r.getClient().getId(),
                    r.getClient().getPrenom() + " " + r.getClient().getNom(), v.getId(),
                    v.getMarque() + " " + v.getModele() + " (" + v.getImmatriculation() + ")", r.getDebut(),
                    r.getFin(), r.getMontant(), r.getStatut().name());
        }
    }
}
