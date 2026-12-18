package com.airport.facturation.service;

import com.airport.common.exception.BusinessRuleException;
import com.airport.facturation.dto.BudgetDto;
import com.airport.facturation.dto.FacturationDto.AvoirRequest;
import com.airport.facturation.dto.FacturationDto.FactureRequest;
import com.airport.facturation.dto.FacturationDto.ReglementRequest;
import com.airport.facturation.entity.BudgetDepartement;
import com.airport.facturation.entity.ClientFacturation;
import com.airport.facturation.entity.DepenseOperationnelle;
import com.airport.facturation.entity.Facture;
import com.airport.facturation.entity.LigneBudget;
import com.airport.facturation.entity.LigneFacture;
import com.airport.facturation.entity.ReglementFacture;
import com.airport.facturation.repository.AvoirFactureRepository;
import com.airport.facturation.repository.BudgetDepartementRepository;
import com.airport.facturation.repository.ClientFacturationRepository;
import com.airport.facturation.repository.ContratCommercialRepository;
import com.airport.facturation.repository.DepenseOperationnelleRepository;
import com.airport.facturation.repository.FactureRepository;
import com.airport.facturation.repository.LigneBudgetRepository;
import com.airport.facturation.repository.LigneFactureRepository;
import com.airport.facturation.repository.PrestationFacturableRepository;
import com.airport.facturation.repository.ReglementFactureRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

/** Invoice totals, validation, payments, credit notes and budget rules. */
@ExtendWith(MockitoExtension.class)
class FacturationRulesTest {

    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 11, 28);

    @Mock private FactureRepository factureRepository;
    @Mock private ClientFacturationRepository clientRepository;
    @Mock private ContratCommercialRepository contratRepository;
    @Mock private LigneFactureRepository ligneRepository;
    @Mock private ReglementFactureRepository reglementRepository;
    @Mock private AvoirFactureRepository avoirRepository;
    @Mock private PrestationFacturableRepository prestationRepository;
    @Mock private LigneBudgetRepository ligneBudgetRepository;
    @Mock private DepenseOperationnelleRepository depenseRepository;
    @Mock private BudgetDepartementRepository budgetRepository;

    private FactureService factures;
    private Clock clock;
    private Facture facture;

    @BeforeEach
    void setUp() {
        clock = Clock.fixed(AUJOURDHUI.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        factures = new FactureService(factureRepository, clientRepository, contratRepository, ligneRepository,
                reglementRepository, avoirRepository, prestationRepository, clock);
        ClientFacturation client = new ClientFacturation();
        client.setId(1L);
        client.setRaisonSociale("Tunisair");
        facture = new Facture();
        facture.setId(10L);
        facture.setClient(client);
        facture.setDateEmission(AUJOURDHUI);
        facture.setDateEcheance(AUJOURDHUI.plusDays(30));
        lenient().when(factureRepository.findById(10L)).thenReturn(Optional.of(facture));
        lenient().when(reglementRepository.findByFactureId(10L)).thenReturn(List.of());
        lenient().when(avoirRepository.findByFactureId(10L)).thenReturn(List.of());
    }

    private static LigneFacture ligne(String quantite, String prix, String tva) {
        LigneFacture ligne = new LigneFacture();
        BigDecimal[] m = Montants.ligne(new BigDecimal(quantite), new BigDecimal(prix), new BigDecimal(tva));
        ligne.setMontantHt(m[0]);
        ligne.setMontantTva(m[1]);
        ligne.setMontantTtc(m[2]);
        return ligne;
    }

    @Test
    void lineAmountsAreComputed() {
        BigDecimal[] m = Montants.ligne(new BigDecimal("220"), new BigDecimal("4.5"), new BigDecimal("19"));
        assertThat(m[0]).isEqualByComparingTo("990");
        assertThat(m[1]).isEqualByComparingTo("188.1");
        assertThat(m[2]).isEqualByComparingTo("1178.1");
    }

    @Test
    void invoiceTotalsAreTheSumOfItsLines() {
        when(ligneRepository.findByFactureId(10L)).thenReturn(List.of(ligne("1", "8750", "19"), ligne("1", "500", "19")));

        factures.recalculer(facture);

        assertThat(facture.getTotalHt()).isEqualByComparingTo("9250");
        assertThat(facture.getTotalTva()).isEqualByComparingTo("1757.5");
        assertThat(facture.getTotalTtc()).isEqualByComparingTo("11007.5");
    }

    @Test
    void emptyInvoiceCannotBeValidated() {
        when(ligneRepository.findByFactureId(10L)).thenReturn(List.of());

        assertThatThrownBy(() -> factures.valider(10L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("sans ligne");
    }

    @Test
    void validationGivesTheNextNumberAndFreezesTheInvoice() {
        when(ligneRepository.findByFactureId(10L)).thenReturn(List.of(ligne("2", "120", "19")));
        when(factureRepository.countByNumeroStartingWith("FA-2026-")).thenReturn(4L);

        var response = factures.valider(10L);

        assertThat(response.numero()).isEqualTo("FA-2026-00005");
        assertThat(response.statut()).isEqualTo("VALIDEE");
        assertThatThrownBy(() -> factures.update(10L,
                new FactureRequest(1L, null, AUJOURDHUI, AUJOURDHUI.plusDays(10), null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("avoir");
        assertThatThrownBy(() -> factures.delete(10L)).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void statusFollowsWhatRemainsDue() {
        facture.setStatut(Facture.Statut.VALIDEE);
        facture.setTotalTtc(new BigDecimal("1000"));

        facture.setMontantRegle(new BigDecimal("400"));
        assertThat(FactureService.statutApresPaiements(facture)).isEqualTo(Facture.Statut.PAYEE_PARTIELLEMENT);
        facture.setMontantRegle(new BigDecimal("1000"));
        assertThat(FactureService.statutApresPaiements(facture)).isEqualTo(Facture.Statut.PAYEE);
        facture.setMontantRegle(BigDecimal.ZERO);
        facture.setTotalAvoirs(new BigDecimal("1000"));
        assertThat(FactureService.statutApresPaiements(facture)).isEqualTo(Facture.Statut.ANNULEE);
    }

    @Test
    void paymentCannotExceedTheAmountDueNorBeEnteredTwice() {
        var reglements = new FactureDetailServices.ReglementService(reglementRepository, factureRepository, factures);
        facture.setStatut(Facture.Statut.VALIDEE);
        facture.setNumero("FA-2026-00001");
        facture.setTotalTtc(new BigDecimal("1000"));
        facture.setMontantRegle(new BigDecimal("600"));

        assertThatThrownBy(() -> reglements.create(new ReglementRequest(10L, "VIR-1", AUJOURDHUI,
                new BigDecimal("500"), "VIREMENT")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("reste dû");

        when(reglementRepository.existsByReference("VIR-2")).thenReturn(true);
        assertThatThrownBy(() -> reglements.create(new ReglementRequest(10L, "vir-2", AUJOURDHUI,
                new BigDecimal("100"), "VIREMENT")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("déjà enregistré");
    }

    @Test
    void paidAmountIsRecomputedAsASumNotIncremented() {
        ReglementFacture r1 = new ReglementFacture();
        r1.setMontant(new BigDecimal("300"));
        ReglementFacture r2 = new ReglementFacture();
        r2.setMontant(new BigDecimal("200"));
        facture.setStatut(Facture.Statut.VALIDEE);
        facture.setMontantRegle(new BigDecimal("999")); // wrong value: must be replaced, not added to
        when(ligneRepository.findByFactureId(10L)).thenReturn(List.of(ligne("1", "1000", "0")));
        when(reglementRepository.findByFactureId(10L)).thenReturn(List.of(r1, r2));

        factures.recalculer(facture);
        factures.recalculer(facture); // twice: still the same result

        assertThat(facture.getMontantRegle()).isEqualByComparingTo("500");
        assertThat(facture.getStatut()).isEqualTo(Facture.Statut.PAYEE_PARTIELLEMENT);
    }

    @Test
    void creditNoteOnlyOnAValidatedInvoiceAndWithinTheAmountDue() {
        var avoirs = new FactureDetailServices.AvoirService(avoirRepository, factureRepository, factures, clock);

        assertThatThrownBy(() -> avoirs.create(new AvoirRequest(10L, "Erreur", new BigDecimal("10"),
                new BigDecimal("19"), null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Un brouillon");

        facture.setStatut(Facture.Statut.VALIDEE);
        facture.setTotalTtc(new BigDecimal("297.5"));
        assertThatThrownBy(() -> avoirs.create(new AvoirRequest(10L, "Erreur", new BigDecimal("300"),
                new BigDecimal("19"), null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("dépasse");
    }

    @Test
    void budgetLinesNeverExceedTheAllocatedAmount() {
        var lignes = new BudgetServices.LigneBudgetService(ligneBudgetRepository, budgetRepository, depenseRepository);
        BudgetDepartement budget = new BudgetDepartement();
        budget.setId(1L);
        budget.setMontantAlloue(new BigDecimal("1000"));
        LigneBudget existante = new LigneBudget();
        existante.setId(2L);
        existante.setMontantPrevu(new BigDecimal("800"));
        when(budgetRepository.findById(1L)).thenReturn(Optional.of(budget));
        when(ligneBudgetRepository.findByBudgetId(1L)).thenReturn(List.of(existante));

        assertThatThrownBy(() -> lignes.create(new BudgetDto.LigneRequest(1L, "AUTRE", "Nouvelle",
                new BigDecimal("300"))))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("dépasseraient");
    }

    @Test
    void expenseNeverExceedsWhatIsLeftOnItsLine() {
        var depenses = new BudgetServices.DepenseService(depenseRepository, ligneBudgetRepository);
        BudgetDepartement budget = new BudgetDepartement();
        budget.setAnnee(2026);
        budget.setStatut(BudgetDepartement.Statut.VALIDE);
        LigneBudget ligne = new LigneBudget();
        ligne.setId(5L);
        ligne.setLibelle("Pièces");
        ligne.setBudget(budget);
        ligne.setMontantPrevu(new BigDecimal("1000"));
        DepenseOperationnelle deja = new DepenseOperationnelle();
        deja.setId(7L);
        deja.setMontant(new BigDecimal("900"));
        when(ligneBudgetRepository.findById(5L)).thenReturn(Optional.of(ligne));
        when(depenseRepository.findByLigneBudgetId(5L)).thenReturn(List.of(deja));

        assertThatThrownBy(() -> depenses.create(new BudgetDto.DepenseRequest(5L, AUJOURDHUI, "Lampes",
                new BigDecimal("150"), null, null, null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("il reste 100");
        lenient().when(depenseRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }
}
