package com.airport.rh.dto;

import com.airport.rh.entity.AffectationPlanning;
import com.airport.rh.entity.AutorisationZone;
import com.airport.rh.entity.BadgeAcces;
import com.airport.rh.entity.Competence;
import com.airport.rh.entity.ContratEmploye;
import com.airport.rh.entity.DecisionConge;
import com.airport.rh.entity.DemandeConge;
import com.airport.rh.entity.Departement;
import com.airport.rh.entity.Employe;
import com.airport.rh.entity.EmployeCompetence;
import com.airport.rh.entity.EmployeFormation;
import com.airport.rh.entity.Formation;
import com.airport.rh.entity.JournalAccesZone;
import com.airport.rh.entity.PlanningTravail;
import com.airport.rh.entity.Pointage;
import com.airport.rh.entity.PosteEmploye;
import com.airport.rh.entity.ZoneAeroport;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Requests and responses of the human resources module. */
public final class RhDto {

    private RhDto() {
    }

    // ---------- organisation ----------
    public record DepartementRequest(@NotBlank @Size(max = 20) String code, @NotBlank @Size(max = 100) String nom,
                                     @Size(max = 300) String description) {
    }

    public record DepartementResponse(Long id, String code, String nom, String description, long effectif) {
        public static DepartementResponse from(Departement d, long effectif) {
            return new DepartementResponse(d.getId(), d.getCode(), d.getNom(), d.getDescription(), effectif);
        }
    }

    public record PosteRequest(@NotBlank @Size(max = 15) String code, @NotBlank @Size(max = 120) String intitule,
                               @NotNull Long departementId, @NotBlank String niveau,
                               @DecimalMin("0") BigDecimal salaireMin, @DecimalMin("0") BigDecimal salaireMax) {
    }

    public record PosteResponse(Long id, String code, String intitule, Long departementId, String departementNom,
                                String niveau, BigDecimal salaireMin, BigDecimal salaireMax) {
        public static PosteResponse from(PosteEmploye p) {
            return new PosteResponse(p.getId(), p.getCode(), p.getIntitule(), p.getDepartement().getId(),
                    p.getDepartement().getNom(), p.getNiveau().name(), p.getSalaireMin(), p.getSalaireMax());
        }
    }

    // ---------- employee ----------
    public record EmployeRequest(@NotBlank @Size(max = 15) String matricule, @NotBlank @Size(max = 80) String nom,
                                 @NotBlank @Size(max = 80) String prenom, @NotBlank @Email @Size(max = 150) String email,
                                 @Size(max = 20) String telephone, LocalDate dateNaissance,
                                 @NotNull LocalDate dateEmbauche, @NotNull Long departementId, @NotNull Long posteId,
                                 Long utilisateurId, String statut) {
    }

    public record EmployeResponse(Long id, String matricule, String nom, String prenom, String nomComplet,
                                  String email, String telephone, LocalDate dateNaissance, LocalDate dateEmbauche,
                                  Long departementId, String departementNom, Long posteId, String posteIntitule,
                                  Long utilisateurId, String utilisateurEmail, String statut,
                                  BigDecimal soldeConges) {
        public static EmployeResponse from(Employe e) {
            return new EmployeResponse(e.getId(), e.getMatricule(), e.getNom(), e.getPrenom(),
                    e.getPrenom() + " " + e.getNom(), e.getEmail(), e.getTelephone(), e.getDateNaissance(),
                    e.getDateEmbauche(), e.getDepartement().getId(), e.getDepartement().getNom(), e.getPoste().getId(),
                    e.getPoste().getIntitule(), e.getUtilisateur() != null ? e.getUtilisateur().getId() : null,
                    e.getUtilisateur() != null ? e.getUtilisateur().getEmail() : null, e.getStatut().name(),
                    e.getSoldeConges());
        }
    }

    public record ContratRequest(@NotNull Long employeId, @NotBlank String typeContrat, @NotNull LocalDate dateDebut,
                                 LocalDate dateFin, @NotNull @DecimalMin("0") BigDecimal salaireMensuel) {
    }

    public record ContratResponse(Long id, Long employeId, String employeNom, String typeContrat,
                                  LocalDate dateDebut, LocalDate dateFin, BigDecimal salaireMensuel, boolean enCours) {
        public static ContratResponse from(ContratEmploye c, LocalDate aujourdhui) {
            boolean enCours = !c.getDateDebut().isAfter(aujourdhui)
                    && (c.getDateFin() == null || !c.getDateFin().isBefore(aujourdhui));
            return new ContratResponse(c.getId(), c.getEmploye().getId(), c.getEmploye().nomComplet(),
                    c.getTypeContrat().name(), c.getDateDebut(), c.getDateFin(), c.getSalaireMensuel(), enCours);
        }
    }

    // ---------- skills and training ----------
    public record CompetenceRequest(@NotBlank @Size(max = 20) String code, @NotBlank @Size(max = 150) String libelle,
                                    @NotBlank String categorie, @Positive Integer validiteMois) {
    }

    public record CompetenceResponse(Long id, String code, String libelle, String categorie, Integer validiteMois) {
        public static CompetenceResponse from(Competence c) {
            return new CompetenceResponse(c.getId(), c.getCode(), c.getLibelle(), c.getCategorie().name(),
                    c.getValiditeMois());
        }
    }

    public record EmployeCompetenceRequest(@NotNull Long employeId, @NotNull Long competenceId,
                                           @NotBlank String niveau, @NotNull LocalDate dateObtention) {
    }

    public record EmployeCompetenceResponse(Long id, Long employeId, String employeNom, Long competenceId,
                                            String competenceLibelle, String categorie, String niveau,
                                            LocalDate dateObtention, LocalDate dateExpiration, boolean valide) {
        public static EmployeCompetenceResponse from(EmployeCompetence ec, LocalDate aujourdhui) {
            return new EmployeCompetenceResponse(ec.getId(), ec.getEmploye().getId(), ec.getEmploye().nomComplet(),
                    ec.getCompetence().getId(), ec.getCompetence().getLibelle(),
                    ec.getCompetence().getCategorie().name(), ec.getNiveau().name(), ec.getDateObtention(),
                    ec.getDateExpiration(), ec.estValideLe(aujourdhui));
        }
    }

    public record FormationRequest(@NotBlank @Size(max = 20) String code, @NotBlank @Size(max = 150) String intitule,
                                   @Size(max = 150) String organisme, Long competenceId,
                                   @NotNull @Positive Integer dureeHeures, @NotNull LocalDate dateDebut,
                                   @NotNull LocalDate dateFin, @NotNull @Positive Integer placesMax) {
    }

    public record FormationResponse(Long id, String code, String intitule, String organisme, Long competenceId,
                                    String competenceLibelle, Integer dureeHeures, LocalDate dateDebut,
                                    LocalDate dateFin, Integer placesMax, long inscrits) {
        public static FormationResponse from(Formation f, long inscrits) {
            return new FormationResponse(f.getId(), f.getCode(), f.getIntitule(), f.getOrganisme(),
                    f.getCompetence() != null ? f.getCompetence().getId() : null,
                    f.getCompetence() != null ? f.getCompetence().getLibelle() : null, f.getDureeHeures(),
                    f.getDateDebut(), f.getDateFin(), f.getPlacesMax(), inscrits);
        }
    }

    public record InscriptionRequest(@NotNull Long formationId, @NotNull Long employeId) {
    }

    public record InscriptionResponse(Long id, Long formationId, String formationIntitule, Long employeId,
                                      String employeNom, String statut) {
        public static InscriptionResponse from(EmployeFormation i) {
            return new InscriptionResponse(i.getId(), i.getFormation().getId(), i.getFormation().getIntitule(),
                    i.getEmploye().getId(), i.getEmploye().nomComplet(), i.getStatut().name());
        }
    }

    // ---------- schedules and time clock ----------
    public record PlanningRequest(@NotNull Long departementId, @NotBlank @Size(max = 120) String libelle,
                                  @NotNull LocalDate dateDebut, @NotNull LocalDate dateFin, String statut) {
    }

    public record PlanningResponse(Long id, String libelle, Long departementId, String departementNom,
                                   LocalDate dateDebut, LocalDate dateFin, String statut) {
        public static PlanningResponse from(PlanningTravail p) {
            return new PlanningResponse(p.getId(), p.getLibelle(), p.getDepartement().getId(),
                    p.getDepartement().getNom(), p.getDateDebut(), p.getDateFin(), p.getStatut().name());
        }
    }

    public record AffectationRequest(@NotNull Long planningId, @NotNull Long employeId, @NotNull LocalDate dateJour,
                                     @NotNull LocalTime heureDebut, @NotNull LocalTime heureFin,
                                     @Size(max = 100) String posteTravail) {
    }

    public record AffectationResponse(Long id, Long planningId, String planningLibelle, Long employeId,
                                      String employeNom, LocalDate dateJour, LocalTime heureDebut, LocalTime heureFin,
                                      String posteTravail) {
        public static AffectationResponse from(AffectationPlanning a) {
            return new AffectationResponse(a.getId(), a.getPlanning().getId(), a.getPlanning().getLibelle(),
                    a.getEmploye().getId(), a.getEmploye().nomComplet(), a.getDateJour(), a.getHeureDebut(),
                    a.getHeureFin(), a.getPosteTravail());
        }
    }

    public record PointageEntreeRequest(@NotNull Long employeId, LocalDateTime heureEntree) {
    }

    public record PointageSortieRequest(LocalDateTime heureSortie) {
    }

    public record PointageResponse(Long id, Long employeId, String employeNom, LocalDate dateJour,
                                   LocalDateTime heureEntree, LocalDateTime heureSortie, Integer retardMinutes,
                                   boolean present) {
        public static PointageResponse from(Pointage p) {
            return new PointageResponse(p.getId(), p.getEmploye().getId(), p.getEmploye().nomComplet(),
                    p.getDateJour(), p.getHeureEntree(), p.getHeureSortie(), p.getRetardMinutes(),
                    p.getHeureSortie() == null);
        }
    }

    // ---------- leave ----------
    public record CongeRequest(@NotNull Long employeId, @NotBlank String typeConge, @NotNull LocalDate dateDebut,
                               @NotNull LocalDate dateFin, @Size(max = 300) String motif) {
    }

    public record CongeResponse(Long id, Long employeId, String employeNom, String typeConge, LocalDate dateDebut,
                                LocalDate dateFin, BigDecimal nombreJours, String motif, String statut,
                                LocalDateTime dateDemande, BigDecimal soldeEmploye) {
        public static CongeResponse from(DemandeConge d) {
            return new CongeResponse(d.getId(), d.getEmploye().getId(), d.getEmploye().nomComplet(),
                    d.getTypeConge().name(), d.getDateDebut(), d.getDateFin(), d.getNombreJours(), d.getMotif(),
                    d.getStatut().name(), d.getDateDemande(), d.getEmploye().getSoldeConges());
        }
    }

    /** The decision on a leave: APPROUVEE or REFUSEE (+ comment, mandatory for a refusal). */
    public record DecisionRequest(@NotBlank String decision, @Size(max = 300) String commentaire) {
    }

    public record DecisionResponse(Long id, Long demandeId, String employeNom, String typeConge, LocalDate dateDebut,
                                   LocalDate dateFin, String decision, String commentaire, String decideur,
                                   LocalDateTime dateDecision) {
        public static DecisionResponse from(DecisionConge d) {
            DemandeConge demande = d.getDemande();
            return new DecisionResponse(d.getId(), demande.getId(), demande.getEmploye().nomComplet(),
                    demande.getTypeConge().name(), demande.getDateDebut(), demande.getDateFin(),
                    d.getDecision().name(), d.getCommentaire(), d.getDecideur(), d.getDateDecision());
        }
    }

    // ---------- badges and zones ----------
    public record ZoneRequest(@NotBlank @Size(max = 15) String code, @NotBlank @Size(max = 100) String nom,
                              @NotBlank String niveauSurete, Long terminalId) {
    }

    public record ZoneResponse(Long id, String code, String nom, String niveauSurete, Long terminalId,
                               String terminalCode) {
        public static ZoneResponse from(ZoneAeroport z) {
            return new ZoneResponse(z.getId(), z.getCode(), z.getNom(), z.getNiveauSurete().name(),
                    z.getTerminal() != null ? z.getTerminal().getId() : null,
                    z.getTerminal() != null ? z.getTerminal().getCode() : null);
        }
    }

    public record BadgeRequest(@NotNull Long employeId, @NotNull LocalDate dateEmission,
                               @NotNull LocalDate dateExpiration, String statut) {
    }

    public record BadgeResponse(Long id, String numero, Long employeId, String employeNom, LocalDate dateEmission,
                                LocalDate dateExpiration, String statut) {
        public static BadgeResponse from(BadgeAcces b) {
            return new BadgeResponse(b.getId(), b.getNumero(), b.getEmploye().getId(), b.getEmploye().nomComplet(),
                    b.getDateEmission(), b.getDateExpiration(), b.getStatut().name());
        }
    }

    public record AutorisationRequest(@NotNull Long badgeId, @NotNull Long zoneId, @NotNull LocalDate dateDebut,
                                      LocalDate dateFin) {
    }

    public record AutorisationResponse(Long id, Long badgeId, String badgeNumero, String employeNom, Long zoneId,
                                       String zoneNom, String niveauSurete, LocalDate dateDebut, LocalDate dateFin) {
        public static AutorisationResponse from(AutorisationZone a) {
            return new AutorisationResponse(a.getId(), a.getBadge().getId(), a.getBadge().getNumero(),
                    a.getBadge().getEmploye().nomComplet(), a.getZone().getId(), a.getZone().getNom(),
                    a.getZone().getNiveauSurete().name(), a.getDateDebut(), a.getDateFin());
        }
    }

    /** A badge read at a door (simulation of a badge reader). */
    public record ControleAccesRequest(@NotBlank @Size(max = 20) String numeroBadge,
                                       @Size(max = 15) String zoneCode, Long zoneId, String sens) {
    }

    public record JournalAccesResponse(Long id, String numeroBadge, String employeNom, String zoneNom,
                                       LocalDateTime dateHeure, String sens, String resultat, String motifRefus) {
        public static JournalAccesResponse from(JournalAccesZone j) {
            return new JournalAccesResponse(j.getId(), j.getNumeroBadge(),
                    j.getBadge() != null ? j.getBadge().getEmploye().nomComplet() : null, j.getZone().getNom(),
                    j.getDateHeure(), j.getSens().name(), j.getResultat().name(), j.getMotifRefus());
        }
    }
}
