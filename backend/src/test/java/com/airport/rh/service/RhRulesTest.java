package com.airport.rh.service;

import com.airport.admin.dto.AdminDto.UtilisateurRequest;
import com.airport.admin.service.AdminServices;
import com.airport.admin.service.JournalSecuriteService;
import com.airport.auth.service.ComptesProteges;
import com.airport.auth.entity.Utilisateur;
import com.airport.auth.repository.RoleRepository;
import com.airport.auth.repository.UtilisateurRepository;
import com.airport.common.exception.BusinessRuleException;
import com.airport.rh.dto.RhDto.AffectationRequest;
import com.airport.rh.dto.RhDto.CongeRequest;
import com.airport.rh.dto.RhDto.ContratRequest;
import com.airport.rh.dto.RhDto.DecisionRequest;
import com.airport.rh.dto.RhDto.PointageEntreeRequest;
import com.airport.rh.entity.AutorisationZone;
import com.airport.rh.entity.BadgeAcces;
import com.airport.rh.entity.Competence;
import com.airport.rh.entity.ContratEmploye;
import com.airport.rh.entity.DemandeConge;
import com.airport.rh.entity.Departement;
import com.airport.rh.entity.Employe;
import com.airport.rh.entity.EmployeCompetence;
import com.airport.rh.entity.PlanningTravail;
import com.airport.rh.entity.Pointage;
import com.airport.rh.entity.ZoneAeroport;
import com.airport.rh.repository.AffectationPlanningRepository;
import com.airport.rh.repository.AutorisationZoneRepository;
import com.airport.rh.repository.BadgeAccesRepository;
import com.airport.rh.repository.ContratEmployeRepository;
import com.airport.rh.repository.DecisionCongeRepository;
import com.airport.rh.repository.DemandeCongeRepository;
import com.airport.rh.repository.EmployeCompetenceRepository;
import com.airport.rh.repository.EmployeRepository;
import com.airport.rh.repository.JournalAccesZoneRepository;
import com.airport.rh.repository.PlanningTravailRepository;
import com.airport.rh.repository.PointageRepository;
import com.airport.rh.repository.ZoneAeroportRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Contracts, leave, shifts, time clock, badge reader and account administration. */
@ExtendWith(MockitoExtension.class)
class RhRulesTest {

    /** Friday 27 November 2026. */
    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 11, 27);

    @Mock private EmployeRepository employeRepository;
    @Mock private ContratEmployeRepository contratRepository;
    @Mock private DemandeCongeRepository congeRepository;
    @Mock private DecisionCongeRepository decisionRepository;
    @Mock private AffectationPlanningRepository affectationRepository;
    @Mock private PlanningTravailRepository planningRepository;
    @Mock private PointageRepository pointageRepository;
    @Mock private BadgeAccesRepository badgeRepository;
    @Mock private ZoneAeroportRepository zoneRepository;
    @Mock private AutorisationZoneRepository autorisationRepository;
    @Mock private EmployeCompetenceRepository employeCompetenceRepository;
    @Mock private JournalAccesZoneRepository journalRepository;
    @Mock private UtilisateurRepository utilisateurRepository;
    @Mock private RoleRepository roleRepository;

    private Clock clock;
    private Employe employe;
    private Departement ops;

    @BeforeEach
    void setUp() {
        clock = Clock.fixed(AUJOURDHUI.atTime(9, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        ops = new Departement();
        ReflectionTestUtils.setField(ops, "id", 1L);
        employe = new Employe();
        employe.setId(5L);
        employe.setNom("Toumi");
        employe.setPrenom("Hichem");
        employe.setDateEmbauche(LocalDate.of(2021, 3, 15));
        employe.setDepartement(ops);
        employe.setSoldeConges(new BigDecimal("4"));
        lenient().when(employeRepository.findById(5L)).thenReturn(Optional.of(employe));
        lenient().when(congeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void workingDaysSkipTheWeekEnd() {
        // Friday 27 -> Monday 30 November 2026 = Friday + Monday
        assertThat(TempsServices.joursOuvres(AUJOURDHUI, AUJOURDHUI.plusDays(3))).isEqualTo(2);
        assertThat(TempsServices.joursOuvres(AUJOURDHUI.plusDays(1), AUJOURDHUI.plusDays(2))).isZero();
    }

    @Test
    void contractsOfAnEmployeeNeverOverlapAndAFixedTermHasAnEnd() {
        var contrats = new OrganisationServices.ContratEmployeService(contratRepository, employeRepository, clock);
        ContratEmploye cdi = new ContratEmploye();
        cdi.setId(1L);
        cdi.setDateDebut(LocalDate.of(2022, 3, 15));
        when(contratRepository.findByEmployeId(5L)).thenReturn(List.of(cdi));

        assertThatThrownBy(() -> contrats.create(new ContratRequest(5L, "CDD", LocalDate.of(2026, 1, 1), null,
                new BigDecimal("1500"))))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("date de fin");
        assertThatThrownBy(() -> contrats.create(new ContratRequest(5L, "CDD", LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 6, 30), new BigDecimal("1500"))))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("déjà un contrat");
    }

    @Test
    void annualLeaveNeedsEnoughBalance() {
        var conges = new TempsServices.CongeService(congeRepository, employeRepository, decisionRepository, clock);
        when(congeRepository.findByEmployeId(5L)).thenReturn(List.of());

        // Monday 30 Nov -> Friday 4 Dec = 5 working days, balance 4
        assertThatThrownBy(() -> conges.create(new CongeRequest(5L, "ANNUEL", AUJOURDHUI.plusDays(3),
                AUJOURDHUI.plusDays(7), null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Solde insuffisant");
    }

    @Test
    void leaveRequestsOfAnEmployeeDoNotOverlap() {
        var conges = new TempsServices.CongeService(congeRepository, employeRepository, decisionRepository, clock);
        DemandeConge existante = new DemandeConge();
        existante.setId(3L);
        existante.setStatut(DemandeConge.Statut.APPROUVEE);
        existante.setDateDebut(AUJOURDHUI.plusDays(5));
        existante.setDateFin(AUJOURDHUI.plusDays(10));
        when(congeRepository.findByEmployeId(5L)).thenReturn(List.of(existante));

        assertThatThrownBy(() -> conges.create(new CongeRequest(5L, "MALADIE", AUJOURDHUI.plusDays(10),
                AUJOURDHUI.plusDays(12), null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("déjà une demande");
    }

    @Test
    void approvalDeductsTheBalanceAndRefusalNeedsAReason() {
        var conges = new TempsServices.CongeService(congeRepository, employeRepository, decisionRepository, clock);
        DemandeConge demande = new DemandeConge();
        demande.setId(8L);
        demande.setEmploye(employe);
        demande.setTypeConge(DemandeConge.Type.ANNUEL);
        demande.setNombreJours(new BigDecimal("3"));
        demande.setDateDebut(AUJOURDHUI.plusDays(3));
        demande.setDateFin(AUJOURDHUI.plusDays(5));
        when(congeRepository.findById(8L)).thenReturn(Optional.of(demande));

        assertThatThrownBy(() -> conges.decider(8L, new DecisionRequest("REFUSEE", " ")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("motivé");

        conges.decider(8L, new DecisionRequest("APPROUVEE", null));
        assertThat(employe.getSoldeConges()).isEqualByComparingTo("1");
        assertThat(demande.getStatut()).isEqualTo(DemandeConge.Statut.APPROUVEE);
    }

    @Test
    void noShiftDuringAnApprovedLeaveNorOverlappingAnotherShift() {
        var affectations = new TempsServices.AffectationService(affectationRepository, planningRepository,
                employeRepository, congeRepository);
        PlanningTravail planning = new PlanningTravail();
        planning.setId(2L);
        planning.setDepartement(ops);
        planning.setDateDebut(AUJOURDHUI.minusDays(2));
        planning.setDateFin(AUJOURDHUI.plusDays(5));
        when(planningRepository.findById(2L)).thenReturn(Optional.of(planning));
        when(affectationRepository.findByEmployeIdAndDateJour(5L, AUJOURDHUI)).thenReturn(List.of());
        DemandeConge conge = new DemandeConge();
        conge.setStatut(DemandeConge.Statut.APPROUVEE);
        conge.setDateDebut(AUJOURDHUI);
        conge.setDateFin(AUJOURDHUI);
        when(congeRepository.findByEmployeId(5L)).thenReturn(List.of(conge));

        assertThatThrownBy(() -> affectations.create(new AffectationRequest(2L, 5L, AUJOURDHUI, LocalTime.of(6, 0),
                LocalTime.of(14, 0), null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("en congé");
        assertThatThrownBy(() -> affectations.create(new AffectationRequest(2L, 5L, AUJOURDHUI, LocalTime.of(6, 0),
                LocalTime.of(20, 0), null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("12 heures");
    }

    @Test
    void anEmployeeCannotClockInTwice() {
        var pointages = new TempsServices.PointageService(pointageRepository, employeRepository, affectationRepository,
                clock);
        Pointage ouvert = new Pointage();
        ouvert.setHeureEntree(AUJOURDHUI.atTime(6, 0));
        when(pointageRepository.findFirstByEmployeIdAndHeureSortieIsNull(5L)).thenReturn(Optional.of(ouvert));

        assertThatThrownBy(() -> pointages.entree(new PointageEntreeRequest(5L, null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("déjà pointé");
    }

    @Test
    void badgeReaderRefusesACriticalZoneWithoutValidSecurityClearance() {
        var lecteur = new AccesServices.ControleAccesService(badgeRepository, zoneRepository, autorisationRepository,
                employeCompetenceRepository, journalRepository, clock);
        BadgeAcces badge = new BadgeAcces();
        badge.setId(4L);
        badge.setEmploye(employe);
        badge.setDateExpiration(AUJOURDHUI.plusDays(100));
        ZoneAeroport piste = new ZoneAeroport();
        piste.setId(9L);
        piste.setNiveauSurete(ZoneAeroport.Niveau.CRITIQUE);
        AutorisationZone autorisation = new AutorisationZone();
        autorisation.setDateDebut(AUJOURDHUI.minusDays(30));
        when(autorisationRepository.findByBadgeIdAndZoneId(4L, 9L)).thenReturn(Optional.of(autorisation));
        Competence surete = new Competence();
        surete.setCategorie(Competence.Categorie.SURETE);
        EmployeCompetence expiree = new EmployeCompetence();
        expiree.setCompetence(surete);
        expiree.setDateObtention(AUJOURDHUI.minusYears(3));
        expiree.setDateExpiration(AUJOURDHUI.minusDays(1));
        when(employeCompetenceRepository.findByEmployeId(5L)).thenReturn(List.of(expiree));

        assertThat(lecteur.motifRefus(badge, piste, AUJOURDHUI)).isEqualTo("Habilitation sûreté expirée");

        expiree.setDateExpiration(AUJOURDHUI.plusDays(1));
        assertThat(lecteur.motifRefus(badge, piste, AUJOURDHUI)).isNull();

        badge.setStatut(BadgeAcces.Statut.SUSPENDU);
        assertThat(lecteur.motifRefus(badge, piste, AUJOURDHUI)).isEqualTo("Badge SUSPENDU");
        assertThat(lecteur.motifRefus(null, piste, AUJOURDHUI)).isEqualTo("Badge inconnu");
    }

    @Test
    void passwordIsHashedAndAnAdminCannotDeactivateHimself() {
        var encoder = new BCryptPasswordEncoder(4);
        var utilisateurs = new AdminServices.UtilisateurAdminService(utilisateurRepository, roleRepository, encoder,
                new ComptesProteges(utilisateurRepository), mock(JournalSecuriteService.class));
        Utilisateur moi = new Utilisateur("admin@airport.tn", "Admin", "Système");
        ReflectionTestUtils.setField(moi, "id", 1L);
        when(utilisateurRepository.findById(1L)).thenReturn(Optional.of(moi));
        when(utilisateurRepository.findByEmail(any())).thenReturn(Optional.empty());
        when(utilisateurRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(Jwt.withTokenValue("t")
                .header("alg", "HS256").subject("1").claim("email", "admin@airport.tn").build()));

        // The password of a NEW account is hashed (an existing one goes through "Mon compte" or a reset).
        String motDePasse = "test-" + "secret-" + 1234;
        var response = utilisateurs.create(new UtilisateurRequest("agent@airport.tn", "Agent", "Test", true,
                List.of(), motDePasse));
        assertThat(response.motDePasseDefini()).isTrue();
        ArgumentCaptor<Utilisateur> cree = ArgumentCaptor.forClass(Utilisateur.class);
        verify(utilisateurRepository).save(cree.capture());
        assertThat(cree.getValue().getMotDePasseHash()).isNotEqualTo(motDePasse).startsWith("$2");
        assertThat(encoder.matches(motDePasse, cree.getValue().getMotDePasseHash())).isTrue();

        assertThatThrownBy(() -> utilisateurs.update(1L, new UtilisateurRequest("admin@airport.tn", "Admin",
                "Système", false, List.of(), null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("propre compte");
    }
}
