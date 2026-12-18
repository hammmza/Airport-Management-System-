package com.airport.parking.dto;

import com.airport.parking.entity.ArretLigneNavette;
import com.airport.parking.entity.ArretTransport;
import com.airport.parking.entity.ConducteurTransport;
import com.airport.parking.entity.CourseNavette;
import com.airport.parking.entity.DemandeTransport;
import com.airport.parking.entity.LigneNavette;
import com.airport.parking.entity.PrestataireTransport;
import com.airport.parking.entity.ReservationNavette;
import com.airport.parking.entity.VehiculeTransport;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/** Ground transport: companies, vehicles, drivers, shuttle lines and trips, ride requests. */
public final class TransportDto {

    private TransportDto() {
    }

    // ---------- company ----------
    public record PrestataireRequest(@NotBlank @Size(max = 100) String nom, @NotBlank String typePrestation,
                                     @Size(max = 20) String telephone, @Email @Size(max = 150) String email,
                                     Boolean actif) {
    }

    public record PrestataireResponse(Long id, String nom, String typePrestation, String telephone, String email,
                                      Boolean actif) {
        public static PrestataireResponse from(PrestataireTransport p) {
            return new PrestataireResponse(p.getId(), p.getNom(), p.getTypePrestation().name(), p.getTelephone(),
                    p.getEmail(), p.getActif());
        }
    }

    // ---------- vehicle ----------
    public record VehiculeRequest(@NotBlank @Size(max = 15) String immatriculation, @NotNull Long prestataireId,
                                  @NotBlank String typeVehicule, @NotNull @Positive Integer capacite,
                                  String statut) {
    }

    public record VehiculeResponse(Long id, String immatriculation, Long prestataireId, String prestataireNom,
                                   String typeVehicule, Integer capacite, String statut) {
        public static VehiculeResponse from(VehiculeTransport v) {
            return new VehiculeResponse(v.getId(), v.getImmatriculation(), v.getPrestataire().getId(),
                    v.getPrestataire().getNom(), v.getTypeVehicule().name(), v.getCapacite(), v.getStatut().name());
        }
    }

    // ---------- driver ----------
    public record ConducteurRequest(@NotNull Long prestataireId, @NotBlank @Size(max = 80) String nom,
                                    @NotBlank @Size(max = 80) String prenom,
                                    @NotBlank @Size(max = 30) String numeroPermis,
                                    @Size(max = 20) String telephone, Boolean actif) {
    }

    public record ConducteurResponse(Long id, Long prestataireId, String prestataireNom, String nom, String prenom,
                                     String nomComplet, String numeroPermis, String telephone, Boolean actif) {
        public static ConducteurResponse from(ConducteurTransport c) {
            return new ConducteurResponse(c.getId(), c.getPrestataire().getId(), c.getPrestataire().getNom(),
                    c.getNom(), c.getPrenom(), c.getPrenom() + " " + c.getNom(), c.getNumeroPermis(),
                    c.getTelephone(), c.getActif());
        }
    }

    // ---------- stop ----------
    public record ArretRequest(@NotBlank @Size(max = 10) String code, @NotBlank @Size(max = 100) String nom,
                               @NotBlank String typeArret, @Size(max = 200) String adresse) {
    }

    public record ArretResponse(Long id, String code, String nom, String typeArret, String adresse) {
        public static ArretResponse from(ArretTransport a) {
            return new ArretResponse(a.getId(), a.getCode(), a.getNom(), a.getTypeArret().name(), a.getAdresse());
        }
    }

    // ---------- shuttle line ----------
    public record LigneRequest(@NotBlank @Size(max = 10) String code, @NotBlank @Size(max = 100) String nom,
                               @NotNull @Positive Integer frequenceMinutes, Boolean actif) {
    }

    public record LigneResponse(Long id, String code, String nom, Integer frequenceMinutes, Boolean actif) {
        public static LigneResponse from(LigneNavette l) {
            return new LigneResponse(l.getId(), l.getCode(), l.getNom(), l.getFrequenceMinutes(), l.getActif());
        }
    }

    public record ArretLigneRequest(@NotNull Long ligneId, @NotNull Long arretId, @NotNull @Positive Integer ordre,
                                    @NotNull @Min(0) Integer minutesDepuisDepart) {
    }

    public record ArretLigneResponse(Long id, Long ligneId, String ligneCode, Long arretId, String arretNom,
                                     Integer ordre, Integer minutesDepuisDepart) {
        public static ArretLigneResponse from(ArretLigneNavette a) {
            return new ArretLigneResponse(a.getId(), a.getLigne().getId(), a.getLigne().getCode(),
                    a.getArret().getId(), a.getArret().getNom(), a.getOrdre(), a.getMinutesDepuisDepart());
        }
    }

    // ---------- shuttle trip ----------
    public record CourseRequest(@NotNull Long ligneId, @NotNull Long vehiculeId, @NotNull Long conducteurId,
                                @NotNull LocalDateTime departPrevu, @NotNull LocalDateTime arriveePrevue) {
    }

    public record CourseResponse(Long id, String libelle, Long ligneId, String ligneCode, Long vehiculeId,
                                 String vehiculeImmatriculation, Integer capacite, Long conducteurId,
                                 String conducteurNom, LocalDateTime departPrevu, LocalDateTime arriveePrevue,
                                 String statut, long placesReservees) {
        public static CourseResponse from(CourseNavette c, long placesReservees) {
            String libelle = c.getLigne().getCode() + " " + c.getDepartPrevu().toLocalDate() + " "
                    + c.getDepartPrevu().toLocalTime();
            return new CourseResponse(c.getId(), libelle, c.getLigne().getId(), c.getLigne().getCode(),
                    c.getVehicule().getId(), c.getVehicule().getImmatriculation(), c.getVehicule().getCapacite(),
                    c.getConducteur().getId(), c.getConducteur().getPrenom() + " " + c.getConducteur().getNom(),
                    c.getDepartPrevu(), c.getArriveePrevue(), c.getStatut().name(), placesReservees);
        }
    }

    public record ReservationNavetteRequest(@NotNull Long courseId, @NotBlank @Size(max = 120) String passagerNom,
                                            @Email @Size(max = 150) String passagerEmail,
                                            @NotNull @Positive Integer nombrePlaces, @NotNull Long arretMonteeId,
                                            @NotNull Long arretDescenteId) {
    }

    public record ReservationNavetteResponse(Long id, Long courseId, String courseLibelle, String passagerNom,
                                             String passagerEmail, Integer nombrePlaces, Long arretMonteeId,
                                             String arretMontee, Long arretDescenteId, String arretDescente,
                                             String statut) {
        public static ReservationNavetteResponse from(ReservationNavette r) {
            CourseNavette c = r.getCourse();
            return new ReservationNavetteResponse(r.getId(), c.getId(),
                    c.getLigne().getCode() + " " + c.getDepartPrevu(), r.getPassagerNom(), r.getPassagerEmail(),
                    r.getNombrePlaces(), r.getArretMontee().getId(), r.getArretMontee().getNom(),
                    r.getArretDescente().getId(), r.getArretDescente().getNom(), r.getStatut().name());
        }
    }

    // ---------- ride request ----------
    public record DemandeRequest(@NotBlank @Size(max = 120) String demandeurNom,
                                 @NotBlank @Size(max = 20) String demandeurTelephone, @NotBlank String typeTransport,
                                 @NotBlank @Size(max = 200) String adressePriseEnCharge,
                                 @NotBlank @Size(max = 200) String destination,
                                 @NotNull LocalDateTime dateHeureSouhaitee, @Positive Integer dureeEstimeeMinutes,
                                 @Positive Integer nombrePassagers, @Size(max = 300) String commentaire) {
    }

    /** Accepting a request: the vehicle and the driver who will do it. */
    public record AcceptationRequest(@NotNull Long vehiculeId, @NotNull Long conducteurId) {
    }

    public record DemandeResponse(Long id, String demandeurNom, String demandeurTelephone, String typeTransport,
                                  String adressePriseEnCharge, String destination, LocalDateTime dateHeureSouhaitee,
                                  Integer dureeEstimeeMinutes, Integer nombrePassagers, Long vehiculeId,
                                  String vehiculeImmatriculation, Long conducteurId, String conducteurNom,
                                  String statut, String commentaire) {
        public static DemandeResponse from(DemandeTransport d) {
            return new DemandeResponse(d.getId(), d.getDemandeurNom(), d.getDemandeurTelephone(),
                    d.getTypeTransport().name(), d.getAdressePriseEnCharge(), d.getDestination(),
                    d.getDateHeureSouhaitee(), d.getDureeEstimeeMinutes(), d.getNombrePassagers(),
                    d.getVehicule() != null ? d.getVehicule().getId() : null,
                    d.getVehicule() != null ? d.getVehicule().getImmatriculation() : null,
                    d.getConducteur() != null ? d.getConducteur().getId() : null,
                    d.getConducteur() != null ? d.getConducteur().getPrenom() + " " + d.getConducteur().getNom()
                            : null,
                    d.getStatut().name(), d.getCommentaire());
        }
    }
}
