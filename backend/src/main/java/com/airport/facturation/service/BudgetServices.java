package com.airport.facturation.service;

import com.airport.common.crud.CrudService;
import com.airport.common.exception.BusinessRuleException;
import com.airport.common.util.Enums;
import com.airport.common.util.Textes;
import com.airport.facturation.dto.BudgetDto.BudgetRequest;
import com.airport.facturation.dto.BudgetDto.BudgetResponse;
import com.airport.facturation.dto.BudgetDto.DepenseRequest;
import com.airport.facturation.dto.BudgetDto.DepenseResponse;
import com.airport.facturation.dto.BudgetDto.LigneRequest;
import com.airport.facturation.dto.BudgetDto.LigneResponse;
import com.airport.facturation.entity.BudgetDepartement;
import com.airport.facturation.entity.DepenseOperationnelle;
import com.airport.facturation.entity.LigneBudget;
import com.airport.facturation.repository.BudgetDepartementRepository;
import com.airport.facturation.repository.DepenseOperationnelleRepository;
import com.airport.facturation.repository.LigneBudgetRepository;
import com.airport.rh.repository.DepartementRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Department budgets. Rules:
 *  - one budget per department and year (database constraint);
 *  - the lines of a budget never add up to more than its allocated amount;
 *  - an expense never exceeds what is left on its line, and a closed budget takes no new expense.
 */
public final class BudgetServices {

    private BudgetServices() {
    }

    static BigDecimal prevu(LigneBudgetRepository ligneRepository, Long budgetId, Long exclureLigneId) {
        return ligneRepository.findByBudgetId(budgetId).stream()
                .filter(l -> !Objects.equals(l.getId(), exclureLigneId))
                .map(LigneBudget::getMontantPrevu).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    static BigDecimal depense(DepenseOperationnelleRepository depenseRepository, Long ligneId, Long exclureId) {
        return depenseRepository.findByLigneBudgetId(ligneId).stream()
                .filter(d -> !Objects.equals(d.getId(), exclureId))
                .map(DepenseOperationnelle::getMontant).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Service
    public static class BudgetService extends CrudService<BudgetDepartement, BudgetRequest, BudgetResponse> {
        private final BudgetDepartementRepository repository;
        private final DepartementRepository departementRepository;
        private final LigneBudgetRepository ligneRepository;
        private final DepenseOperationnelleRepository depenseRepository;

        public BudgetService(BudgetDepartementRepository repository, DepartementRepository departementRepository,
                             LigneBudgetRepository ligneRepository, DepenseOperationnelleRepository depenseRepository) {
            this.repository = repository;
            this.departementRepository = departementRepository;
            this.ligneRepository = ligneRepository;
            this.depenseRepository = depenseRepository;
        }

        @Override protected JpaRepository<BudgetDepartement, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Budget"; }
        @Override protected BudgetDepartement newEntity() { return new BudgetDepartement(); }
        @Override protected Sort sort() { return Sort.by(Sort.Direction.DESC, "annee"); }

        @Override
        protected void apply(BudgetRequest request, BudgetDepartement budget) {
            if (budget.getId() != null) {
                BigDecimal dejaPrevu = prevu(ligneRepository, budget.getId(), null);
                if (request.montantAlloue().compareTo(dejaPrevu) < 0) {
                    throw new BusinessRuleException("Le budget ne peut pas être inférieur à ses lignes (" + dejaPrevu
                            + " DT).");
                }
            }
            budget.setDepartement(trouver(departementRepository, request.departementId(), "Département"));
            budget.setAnnee(request.annee());
            budget.setMontantAlloue(request.montantAlloue());
            BudgetDepartement.Statut statut = Enums.parse(BudgetDepartement.Statut.class, request.statut(), "Statut");
            budget.setStatut(statut != null ? statut : BudgetDepartement.Statut.PREVISIONNEL);
        }

        @Override
        protected BudgetResponse toResponse(BudgetDepartement entity) {
            BigDecimal prevu = entity.getId() == null ? BigDecimal.ZERO : prevu(ligneRepository, entity.getId(), null);
            BigDecimal depense = entity.getId() == null ? BigDecimal.ZERO
                    : ligneRepository.findByBudgetId(entity.getId()).stream()
                    .map(l -> BudgetServices.depense(depenseRepository, l.getId(), null))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            return BudgetResponse.from(entity, prevu, depense);
        }
    }

    @Service
    public static class LigneBudgetService extends CrudService<LigneBudget, LigneRequest, LigneResponse> {
        private final LigneBudgetRepository repository;
        private final BudgetDepartementRepository budgetRepository;
        private final DepenseOperationnelleRepository depenseRepository;

        public LigneBudgetService(LigneBudgetRepository repository, BudgetDepartementRepository budgetRepository,
                                  DepenseOperationnelleRepository depenseRepository) {
            this.repository = repository;
            this.budgetRepository = budgetRepository;
            this.depenseRepository = depenseRepository;
        }

        @Override protected JpaRepository<LigneBudget, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Ligne de budget"; }
        @Override protected LigneBudget newEntity() { return new LigneBudget(); }

        @Override
        protected List<LigneBudget> search(Map<String, String> filters) {
            Long budgetId = filterLong(filters, "budgetId");
            return repository.findAll(sort()).stream()
                    .filter(l -> budgetId == null || Objects.equals(l.getBudget().getId(), budgetId))
                    .toList();
        }

        @Override
        protected void apply(LigneRequest request, LigneBudget ligne) {
            BudgetDepartement budget = trouver(budgetRepository, request.budgetId(), "Budget");
            BigDecimal total = prevu(repository, budget.getId(), ligne.getId()).add(request.montantPrevu());
            if (total.compareTo(budget.getMontantAlloue()) > 0) {
                throw new BusinessRuleException("Les lignes dépasseraient le budget alloué ("
                        + budget.getMontantAlloue() + " DT) : " + total + " DT.");
            }
            if (ligne.getId() != null) {
                BigDecimal dejaDepense = depense(depenseRepository, ligne.getId(), null);
                if (request.montantPrevu().compareTo(dejaDepense) < 0) {
                    throw new BusinessRuleException("Cette ligne a déjà " + dejaDepense + " DT de dépenses.");
                }
            }
            ligne.setBudget(budget);
            ligne.setCategorie(Enums.required(LigneBudget.Categorie.class, request.categorie(), "Catégorie"));
            ligne.setLibelle(request.libelle().trim());
            ligne.setMontantPrevu(request.montantPrevu());
        }

        @Override
        protected LigneResponse toResponse(LigneBudget entity) {
            BigDecimal depense = entity.getId() == null ? BigDecimal.ZERO : depense(depenseRepository, entity.getId(), null);
            return LigneResponse.from(entity, depense);
        }
    }

    @Service
    public static class DepenseService extends CrudService<DepenseOperationnelle, DepenseRequest, DepenseResponse> {
        private final DepenseOperationnelleRepository repository;
        private final LigneBudgetRepository ligneRepository;

        public DepenseService(DepenseOperationnelleRepository repository, LigneBudgetRepository ligneRepository) {
            this.repository = repository;
            this.ligneRepository = ligneRepository;
        }

        @Override protected JpaRepository<DepenseOperationnelle, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Dépense"; }
        @Override protected DepenseOperationnelle newEntity() { return new DepenseOperationnelle(); }
        @Override protected Sort sort() { return Sort.by(Sort.Direction.DESC, "dateDepense"); }

        @Override
        protected List<DepenseOperationnelle> search(Map<String, String> filters) {
            Long ligneId = filterLong(filters, "ligneBudgetId");
            return repository.findAll(sort()).stream()
                    .filter(d -> ligneId == null || Objects.equals(d.getLigneBudget().getId(), ligneId))
                    .toList();
        }

        @Override
        protected void apply(DepenseRequest request, DepenseOperationnelle depense) {
            LigneBudget ligne = trouver(ligneRepository, request.ligneBudgetId(), "Ligne de budget");
            if (ligne.getBudget().getStatut() == BudgetDepartement.Statut.CLOTURE) {
                throw new BusinessRuleException("Le budget " + ligne.getBudget().getAnnee() + " est clôturé.");
            }
            if (request.dateDepense().getYear() != ligne.getBudget().getAnnee()) {
                throw new BusinessRuleException("La dépense doit être datée de l'année du budget ("
                        + ligne.getBudget().getAnnee() + ").");
            }
            BigDecimal reste = ligne.getMontantPrevu().subtract(depense(repository, ligne.getId(), depense.getId()));
            if (request.montant().compareTo(reste) > 0) {
                throw new BusinessRuleException("Budget insuffisant sur « " + ligne.getLibelle() + " » : il reste "
                        + reste + " DT.");
            }
            depense.setLigneBudget(ligne);
            depense.setDateDepense(request.dateDepense());
            depense.setLibelle(request.libelle().trim());
            depense.setMontant(Montants.arrondi(request.montant()));
            depense.setFournisseur(Textes.nettoyer(request.fournisseur()));
            depense.setReferencePiece(Textes.nettoyer(request.referencePiece()));
            DepenseOperationnelle.Statut statut =
                    Enums.parse(DepenseOperationnelle.Statut.class, request.statut(), "Statut");
            depense.setStatut(statut != null ? statut : DepenseOperationnelle.Statut.ENGAGEE);
        }

        @Override
        protected DepenseResponse toResponse(DepenseOperationnelle entity) {
            return DepenseResponse.from(entity);
        }
    }
}
