package com.airport.facturation.dto;

import com.airport.facturation.entity.BudgetDepartement;
import com.airport.facturation.entity.DepenseOperationnelle;
import com.airport.facturation.entity.LigneBudget;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Department budgets, budget lines and operating expenses. */
public final class BudgetDto {

    private BudgetDto() {
    }

    public record BudgetRequest(@NotNull Long departementId, @NotNull @Min(2000) @Max(2100) Integer annee,
                                @NotNull @DecimalMin("0") BigDecimal montantAlloue, String statut) {
    }

    /** @param montantPrevu sum of the lines; montantDepense sum of the expenses */
    public record BudgetResponse(Long id, String libelle, Long departementId, String departementNom, Integer annee,
                                 BigDecimal montantAlloue, BigDecimal montantPrevu, BigDecimal montantDepense,
                                 BigDecimal tauxConsommation, String statut) {
        public static BudgetResponse from(BudgetDepartement b, BigDecimal prevu, BigDecimal depense) {
            BigDecimal taux = b.getMontantAlloue().signum() == 0 ? BigDecimal.ZERO
                    : depense.multiply(BigDecimal.valueOf(100))
                    .divide(b.getMontantAlloue(), 1, java.math.RoundingMode.HALF_UP);
            return new BudgetResponse(b.getId(), b.getDepartement().getNom() + " " + b.getAnnee(),
                    b.getDepartement().getId(), b.getDepartement().getNom(), b.getAnnee(), b.getMontantAlloue(),
                    prevu, depense, taux, b.getStatut().name());
        }
    }

    public record LigneRequest(@NotNull Long budgetId, @NotBlank String categorie,
                               @NotBlank @Size(max = 150) String libelle,
                               @NotNull @DecimalMin("0") BigDecimal montantPrevu) {
    }

    public record LigneResponse(Long id, Long budgetId, String budgetLibelle, String categorie, String libelle,
                                String libelleComplet, BigDecimal montantPrevu, BigDecimal montantDepense,
                                BigDecimal reste) {
        public static LigneResponse from(LigneBudget l, BigDecimal depense) {
            String budget = l.getBudget().getDepartement().getNom() + " " + l.getBudget().getAnnee();
            return new LigneResponse(l.getId(), l.getBudget().getId(), budget, l.getCategorie().name(),
                    l.getLibelle(), budget + " — " + l.getLibelle(), l.getMontantPrevu(), depense,
                    l.getMontantPrevu().subtract(depense));
        }
    }

    public record DepenseRequest(@NotNull Long ligneBudgetId, @NotNull LocalDate dateDepense,
                                 @NotBlank @Size(max = 200) String libelle,
                                 @NotNull @DecimalMin("0.001") BigDecimal montant,
                                 @Size(max = 150) String fournisseur, @Size(max = 40) String referencePiece,
                                 String statut) {
    }

    public record DepenseResponse(Long id, Long ligneBudgetId, String ligneLibelle, String departementNom,
                                  LocalDate dateDepense, String libelle, BigDecimal montant, String fournisseur,
                                  String referencePiece, String statut) {
        public static DepenseResponse from(DepenseOperationnelle d) {
            LigneBudget l = d.getLigneBudget();
            return new DepenseResponse(d.getId(), l.getId(), l.getLibelle(),
                    l.getBudget().getDepartement().getNom(), d.getDateDepense(), d.getLibelle(), d.getMontant(),
                    d.getFournisseur(), d.getReferencePiece(), d.getStatut().name());
        }
    }
}
