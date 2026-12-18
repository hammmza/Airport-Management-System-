package com.airport.facturation.service;

import com.airport.common.crud.Indicateur;
import com.airport.facturation.entity.BudgetDepartement;
import com.airport.facturation.entity.DepenseOperationnelle;
import com.airport.facturation.entity.Facture;
import com.airport.facturation.entity.PrestationFacturable;
import com.airport.facturation.entity.ReglementFacture;
import com.airport.facturation.repository.BudgetDepartementRepository;
import com.airport.facturation.repository.DepenseOperationnelleRepository;
import com.airport.facturation.repository.FactureRepository;
import com.airport.facturation.repository.PrestationFacturableRepository;
import com.airport.facturation.repository.ReglementFactureRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/** Financial dashboard: GET /api/facturation/tableau-de-bord. */
@Service
@Transactional(readOnly = true)
public class FinanceDashboardService {

    private final FactureRepository factureRepository;
    private final ReglementFactureRepository reglementRepository;
    private final PrestationFacturableRepository prestationRepository;
    private final BudgetDepartementRepository budgetRepository;
    private final DepenseOperationnelleRepository depenseRepository;
    private final Clock clock;

    public FinanceDashboardService(FactureRepository factureRepository, ReglementFactureRepository reglementRepository,
                                   PrestationFacturableRepository prestationRepository,
                                   BudgetDepartementRepository budgetRepository,
                                   DepenseOperationnelleRepository depenseRepository, Clock clock) {
        this.factureRepository = factureRepository;
        this.reglementRepository = reglementRepository;
        this.prestationRepository = prestationRepository;
        this.budgetRepository = budgetRepository;
        this.depenseRepository = depenseRepository;
        this.clock = clock;
    }

    public List<Indicateur> indicateurs() {
        LocalDate aujourdhui = LocalDate.now(clock);
        YearMonth mois = YearMonth.from(aujourdhui);
        List<Facture> factures = factureRepository.findAll();

        BigDecimal factureMois = somme(factures.stream()
                .filter(f -> !f.estBrouillon() && YearMonth.from(f.getDateEmission()).equals(mois))
                .map(f -> f.getTotalTtc().subtract(f.getTotalAvoirs())).toList());
        BigDecimal encaisseMois = somme(reglementRepository.findAll().stream()
                .filter(r -> YearMonth.from(r.getDateReglement()).equals(mois))
                .map(ReglementFacture::getMontant).toList());
        BigDecimal creances = somme(factures.stream()
                .filter(f -> !f.estBrouillon() && f.getStatut() != Facture.Statut.ANNULEE)
                .map(Facture::resteDu).toList());
        long enRetard = factures.stream().filter(f -> FactureService.estEnRetard(f, aujourdhui)).count();
        long brouillons = factures.stream().filter(Facture::estBrouillon).count();
        long aFacturer = prestationRepository.findAll().stream()
                .filter(p -> p.getStatut() == PrestationFacturable.Statut.A_FACTURER).count();

        BigDecimal alloue = somme(budgetRepository.findAll().stream()
                .filter(b -> b.getAnnee() == aujourdhui.getYear()).map(BudgetDepartement::getMontantAlloue).toList());
        BigDecimal depense = somme(depenseRepository.findAll().stream()
                .filter(d -> d.getDateDepense().getYear() == aujourdhui.getYear())
                .map(DepenseOperationnelle::getMontant).toList());
        long consommation = alloue.signum() == 0 ? 0
                : depense.multiply(BigDecimal.valueOf(100)).divide(alloue, 0, RoundingMode.HALF_UP).longValue();

        return List.of(
                Indicateur.of("Facturé ce mois", factureMois + " DT", "TTC, avoirs déduits", "info"),
                Indicateur.of("Encaissé ce mois", encaisseMois + " DT", "règlements reçus", "success"),
                Indicateur.of("Créances clients", creances + " DT", "reste à encaisser", "neutral"),
                Indicateur.of("Factures en retard", enRetard, "échéance dépassée", enRetard > 0 ? "danger" : "success"),
                Indicateur.of("Brouillons", brouillons, aFacturer + " prestation(s) à facturer",
                        brouillons + aFacturer > 0 ? "warning" : "neutral"),
                Indicateur.of("Budget consommé", consommation + " %", depense + " DT sur " + alloue + " DT",
                        consommation >= 90 ? "danger" : consommation >= 70 ? "warning" : "success"));
    }

    private static BigDecimal somme(List<BigDecimal> montants) {
        return Montants.arrondi(montants.stream().reduce(BigDecimal.ZERO, BigDecimal::add));
    }
}
