package com.airport.maintenance.dto;

import com.airport.maintenance.entity.ActionCorrective;
import com.airport.maintenance.entity.ActionIncident;
import com.airport.maintenance.entity.CategorieIncident;
import com.airport.maintenance.entity.ConstatInspection;
import com.airport.maintenance.entity.Equipement;
import com.airport.maintenance.entity.ExerciceUrgence;
import com.airport.maintenance.entity.Incident;
import com.airport.maintenance.entity.InspectionAeroport;
import com.airport.maintenance.entity.Intervention;
import com.airport.maintenance.entity.OrdreTravail;
import com.airport.maintenance.entity.ParticipantExerciceUrgence;
import com.airport.maintenance.entity.PieceIntervention;
import com.airport.maintenance.entity.PlanMaintenance;
import com.airport.operations.entity.Terminal;
import com.airport.rh.entity.Employe;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Requests and responses of the maintenance and incidents module. */
public final class MaintenanceDto {

    private MaintenanceDto() {
    }

    private static Long idDuTerminal(Terminal t) {
        return t != null ? t.getId() : null;
    }

    private static String codeDuTerminal(Terminal t) {
        return t != null ? t.getCode() : null;
    }

    private static String nomDe(Employe e) {
        return e != null ? e.nomComplet() : null;
    }

    /** An active employee, as offered in the maintenance choices (no HR detail). */
    public record PersonnelResponse(Long id, String matricule, String nomComplet, String departementNom) {
        public static PersonnelResponse from(Employe e) {
            return new PersonnelResponse(e.getId(), e.getMatricule(), e.nomComplet(), e.getDepartement().getNom());
        }
    }

    // ---------- equipment and preventive maintenance ----------
    public record EquipementRequest(@NotBlank @Size(max = 20) String code, @NotBlank @Size(max = 120) String nom,
                                    @NotBlank String typeEquipement, Long terminalId,
                                    @Size(max = 150) String localisation, @Size(max = 60) String numeroSerie,
                                    @Size(max = 100) String fabricant, LocalDate dateMiseService,
                                    @NotBlank String criticite, String statut) {
    }

    public record EquipementResponse(Long id, String code, String nom, String typeEquipement, Long terminalId,
                                     String terminalCode, String localisation, String numeroSerie, String fabricant,
                                     LocalDate dateMiseService, String criticite, String statut,
                                     LocalDate dateDerniereMaintenance) {
        public static EquipementResponse from(Equipement e) {
            return new EquipementResponse(e.getId(), e.getCode(), e.getNom(), e.getTypeEquipement().name(),
                    idDuTerminal(e.getTerminal()), codeDuTerminal(e.getTerminal()), e.getLocalisation(), e.getNumeroSerie(),
                    e.getFabricant(), e.getDateMiseService(), e.getCriticite().name(), e.getStatut().name(),
                    e.getDateDerniereMaintenance());
        }
    }

    public record PlanRequest(@NotNull Long equipementId, @NotBlank @Size(max = 150) String libelle,
                              @NotNull @Min(1) @Max(3650) Integer frequenceJours,
                              @DecimalMin(value = "0.1") BigDecimal dureeEstimeeHeures,
                              LocalDate derniereExecution, LocalDate prochaineEcheance, Boolean actif) {
    }

    public record PlanResponse(Long id, Long equipementId, String equipementCode, String equipementNom,
                               String libelle, Integer frequenceJours, BigDecimal dureeEstimeeHeures,
                               LocalDate derniereExecution, LocalDate prochaineEcheance, boolean actif,
                               boolean enRetard) {
        public static PlanResponse from(PlanMaintenance p, LocalDate aujourdhui) {
            return new PlanResponse(p.getId(), p.getEquipement().getId(), p.getEquipement().getCode(),
                    p.getEquipement().getNom(), p.getLibelle(), p.getFrequenceJours(), p.getDureeEstimeeHeures(),
                    p.getDerniereExecution(), p.getProchaineEcheance(), p.isActif(),
                    p.isActif() && p.getProchaineEcheance().isBefore(aujourdhui));
        }
    }

    // ---------- incidents ----------
    public record CategorieRequest(@NotBlank @Size(max = 20) String code, @NotBlank @Size(max = 100) String libelle,
                                   @NotBlank String graviteDefaut,
                                   @NotNull @Min(1) @Max(2000) Integer delaiResolutionHeures) {
    }

    public record CategorieResponse(Long id, String code, String libelle, String graviteDefaut,
                                    Integer delaiResolutionHeures) {
        public static CategorieResponse from(CategorieIncident c) {
            return new CategorieResponse(c.getId(), c.getCode(), c.getLibelle(), c.getGraviteDefaut().name(),
                    c.getDelaiResolutionHeures());
        }
    }

    /** Declaration (POST) or correction (PUT) of an incident; the severity defaults to the category's. */
    public record IncidentRequest(@NotBlank @Size(max = 150) String titre,
                                  @NotBlank @Size(max = 4000) String description,
                                  @NotNull Long categorieId, String gravite, Long equipementId, Long terminalId,
                                  @Size(max = 150) String localisation) {
    }

    public record IncidentResponse(Long id, String reference, String titre, String description, Long categorieId,
                                   String categorieLibelle, String gravite, String statut, Long equipementId,
                                   String equipementNom, Long terminalId, String terminalCode, String localisation,
                                   String declarePar, LocalDateTime dateDeclaration, LocalDateTime dateResolution,
                                   LocalDateTime dateCloture, LocalDateTime echeance, boolean enRetard) {
        public static IncidentResponse from(Incident i, LocalDateTime maintenant) {
            return new IncidentResponse(i.getId(), i.getReference(), i.getTitre(), i.getDescription(),
                    i.getCategorie().getId(), i.getCategorie().getLibelle(), i.getGravite().name(),
                    i.getStatut().name(),
                    i.getEquipement() != null ? i.getEquipement().getId() : null,
                    i.getEquipement() != null ? i.getEquipement().getNom() : null,
                    idDuTerminal(i.getTerminal()), codeDuTerminal(i.getTerminal()), i.getLocalisation(), i.getDeclarePar(),
                    i.getDateDeclaration(), i.getDateResolution(), i.getDateCloture(),
                    i.getDateDeclaration().plusHours(i.getCategorie().getDelaiResolutionHeures()),
                    i.estEnRetard(maintenant));
        }
    }

    /** POST /api/incidents/{id}/commentaires */
    public record CommentaireRequest(@NotBlank @Size(max = 500) String commentaire) {
    }

    public record ActionIncidentResponse(Long id, Long incidentId, String incidentReference, String typeAction,
                                         String description, String auteur, LocalDateTime dateAction) {
        public static ActionIncidentResponse from(ActionIncident a) {
            return new ActionIncidentResponse(a.getId(), a.getIncident().getId(), a.getIncident().getReference(),
                    a.getTypeAction().name(), a.getDescription(), a.getAuteur(), a.getDateAction());
        }
    }

    // ---------- work orders, interventions, parts ----------
    public record OrdreRequest(@NotNull Long equipementId, Long incidentId, Long planId, @NotBlank String typeOrdre,
                               @NotBlank String priorite, @NotBlank @Size(max = 500) String description,
                               Long technicienId, LocalDate datePrevue) {
    }

    public record OrdreResponse(Long id, String numero, Long equipementId, String equipementCode,
                                String equipementNom, Long incidentId, String incidentReference, Long planId,
                                String typeOrdre, String priorite, String description, Long technicienId,
                                String technicienNom, LocalDateTime dateCreation, LocalDate datePrevue,
                                String statut, LocalDateTime dateDebut, LocalDateTime dateFin) {
        public static OrdreResponse from(OrdreTravail o) {
            return new OrdreResponse(o.getId(), o.getNumero(), o.getEquipement().getId(), o.getEquipement().getCode(),
                    o.getEquipement().getNom(),
                    o.getIncident() != null ? o.getIncident().getId() : null,
                    o.getIncident() != null ? o.getIncident().getReference() : null,
                    o.getPlan() != null ? o.getPlan().getId() : null,
                    o.getTypeOrdre().name(), o.getPriorite().name(), o.getDescription(),
                    o.getTechnicien() != null ? o.getTechnicien().getId() : null, nomDe(o.getTechnicien()),
                    o.getDateCreation(), o.getDatePrevue(), o.getStatut().name(), o.getDateDebut(), o.getDateFin());
        }
    }

    public record InterventionRequest(@NotNull Long ordreId, @NotNull Long technicienId,
                                      @NotNull LocalDateTime dateDebut, LocalDateTime dateFin,
                                      @Size(max = 1000) String compteRendu) {
    }

    public record InterventionResponse(Long id, Long ordreId, String ordreNumero, String equipementNom,
                                       Long technicienId, String technicienNom, LocalDateTime dateDebut,
                                       LocalDateTime dateFin, Long dureeMinutes, String compteRendu) {
        public static InterventionResponse from(Intervention i) {
            Long duree = i.getDateFin() != null
                    ? java.time.Duration.between(i.getDateDebut(), i.getDateFin()).toMinutes() : null;
            return new InterventionResponse(i.getId(), i.getOrdre().getId(), i.getOrdre().getNumero(),
                    i.getOrdre().getEquipement().getNom(), i.getTechnicien().getId(), nomDe(i.getTechnicien()),
                    i.getDateDebut(), i.getDateFin(), duree, i.getCompteRendu());
        }
    }

    public record PieceRequest(@NotNull Long interventionId, @NotNull Long articleId, @NotNull Long entrepotId,
                               @NotNull @Positive BigDecimal quantite) {
    }

    public record PieceResponse(Long id, Long interventionId, String ordreNumero, Long articleId,
                                String articleReference, String articleDesignation, Long entrepotId,
                                String entrepotCode, BigDecimal quantite, Long mouvementId) {
        public static PieceResponse from(PieceIntervention p) {
            return new PieceResponse(p.getId(), p.getIntervention().getId(), p.getIntervention().getOrdre().getNumero(),
                    p.getArticle().getId(), p.getArticle().getReference(), p.getArticle().getDesignation(),
                    p.getEntrepot().getId(), p.getEntrepot().getCode(), p.getQuantite(),
                    p.getMouvement() != null ? p.getMouvement().getId() : null);
        }
    }

    // ---------- inspections and corrective actions ----------
    public record InspectionRequest(@NotBlank String typeInspection, Long terminalId,
                                    @NotBlank @Size(max = 150) String zoneInspectee,
                                    @NotNull LocalDate dateInspection, @NotBlank @Size(max = 150) String inspecteur,
                                    @Size(max = 1000) String conclusion) {
    }

    public record InspectionResponse(Long id, String reference, String typeInspection, Long terminalId,
                                     String terminalCode, String zoneInspectee, LocalDate dateInspection,
                                     String inspecteur, String statut, String conclusion, long constats,
                                     long actionsOuvertes) {
        public static InspectionResponse from(InspectionAeroport i, long constats, long actionsOuvertes) {
            return new InspectionResponse(i.getId(), i.getReference(), i.getTypeInspection().name(),
                    idDuTerminal(i.getTerminal()), codeDuTerminal(i.getTerminal()), i.getZoneInspectee(), i.getDateInspection(),
                    i.getInspecteur(), i.getStatut().name(), i.getConclusion(), constats, actionsOuvertes);
        }
    }

    public record ConstatRequest(@NotNull Long inspectionId, @NotBlank @Size(max = 500) String description,
                                 @NotBlank String gravite, Long equipementId) {
    }

    public record ConstatResponse(Long id, Long inspectionId, String inspectionReference, String description,
                                  String gravite, Long equipementId, String equipementNom) {
        public static ConstatResponse from(ConstatInspection c) {
            return new ConstatResponse(c.getId(), c.getInspection().getId(), c.getInspection().getReference(),
                    c.getDescription(), c.getGravite().name(),
                    c.getEquipement() != null ? c.getEquipement().getId() : null,
                    c.getEquipement() != null ? c.getEquipement().getNom() : null);
        }
    }

    public record ActionCorrectiveRequest(Long constatId, Long incidentId,
                                          @NotBlank @Size(max = 500) String description,
                                          @NotBlank @Size(max = 150) String responsable,
                                          @NotNull LocalDate echeance) {
    }

    public record ActionCorrectiveResponse(Long id, Long constatId, Long incidentId, String origine,
                                           String description, String responsable, LocalDate echeance,
                                           String statut, LocalDate dateRealisation, boolean enRetard) {
        public static ActionCorrectiveResponse from(ActionCorrective a, LocalDate aujourdhui) {
            String origine = a.getConstat() != null
                    ? "Inspection " + a.getConstat().getInspection().getReference()
                    : "Incident " + a.getIncident().getReference();
            return new ActionCorrectiveResponse(a.getId(),
                    a.getConstat() != null ? a.getConstat().getId() : null,
                    a.getIncident() != null ? a.getIncident().getId() : null, origine, a.getDescription(),
                    a.getResponsable(), a.getEcheance(), a.getStatut().name(), a.getDateRealisation(),
                    !a.estFaite() && a.getEcheance().isBefore(aujourdhui));
        }
    }

    // ---------- emergency drills ----------
    public record ExerciceRequest(@NotBlank @Size(max = 150) String intitule, @NotBlank String typeExercice,
                                  @NotNull LocalDateTime dateHeure, @NotBlank @Size(max = 150) String lieu,
                                  Long terminalId, @Min(1) @Max(1440) Integer dureeMinutes) {
    }

    public record ExerciceResponse(Long id, String intitule, String typeExercice, LocalDateTime dateHeure,
                                   String lieu, Long terminalId, String terminalCode, Integer dureeMinutes,
                                   String statut, String bilan, long participants, long presents) {
        public static ExerciceResponse from(ExerciceUrgence e, long participants, long presents) {
            return new ExerciceResponse(e.getId(), e.getIntitule(), e.getTypeExercice().name(), e.getDateHeure(),
                    e.getLieu(), idDuTerminal(e.getTerminal()), codeDuTerminal(e.getTerminal()), e.getDureeMinutes(),
                    e.getStatut().name(), e.getBilan(), participants, presents);
        }
    }

    /** POST /exercices/{id}/bilan: the drill is done (REALISE) with its report, or cancelled (ANNULE). */
    public record BilanRequest(@NotBlank String statut, @Size(max = 1000) String bilan) {
    }

    public record ParticipantRequest(@NotNull Long exerciceId, @NotNull Long employeId,
                                     @Size(max = 80) String roleExercice, Boolean present) {
    }

    public record ParticipantResponse(Long id, Long exerciceId, String exerciceIntitule, Long employeId,
                                      String employeNom, String roleExercice, Boolean present) {
        public static ParticipantResponse from(ParticipantExerciceUrgence p) {
            return new ParticipantResponse(p.getId(), p.getExercice().getId(), p.getExercice().getIntitule(),
                    p.getEmploye().getId(), nomDe(p.getEmploye()), p.getRoleExercice(), p.getPresent());
        }
    }
}
