package com.airport.fret.service;

import com.airport.auth.entity.Utilisateur;
import com.airport.auth.repository.UtilisateurRepository;
import com.airport.common.exception.BusinessRuleException;
import com.airport.communication.dto.CommunicationDto.NotificationRequest;
import com.airport.communication.entity.AnnonceAeroport;
import com.airport.communication.entity.DestinataireNotification;
import com.airport.communication.entity.NotificationAms;
import com.airport.communication.repository.AnnonceAeroportRepository;
import com.airport.communication.repository.DestinataireNotificationRepository;
import com.airport.communication.repository.NotificationAmsRepository;
import com.airport.communication.service.CommunicationServices;
import com.airport.fret.dto.FretDto.ExpeditionRequest;
import com.airport.fret.dto.FretDto.StatutRequest;
import com.airport.fret.entity.ExpeditionFret;
import com.airport.fret.entity.TacheFret;
import com.airport.fret.repository.ExpeditionFretRepository;
import com.airport.fret.repository.HistoriqueFretRepository;
import com.airport.fret.repository.TacheFretRepository;
import com.airport.operations.entity.CompagnieAerienne;
import com.airport.operations.entity.StatutVol;
import com.airport.operations.entity.Vol;
import com.airport.operations.repository.CompagnieAerienneRepository;
import com.airport.operations.repository.VolRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Freight life cycle and internal notifications. */
@ExtendWith(MockitoExtension.class)
class FretCommunicationRulesTest {

    private static final Instant MAINTENANT = Instant.parse("2026-11-28T10:00:00Z");

    @Mock private ExpeditionFretRepository expeditionRepository;
    @Mock private CompagnieAerienneRepository compagnieRepository;
    @Mock private VolRepository volRepository;
    @Mock private HistoriqueFretRepository historiqueRepository;
    @Mock private TacheFretRepository tacheRepository;
    @Mock private CommunicationServices.NotificationService notificationService;
    @Mock private NotificationAmsRepository notificationRepository;
    @Mock private DestinataireNotificationRepository destinataireRepository;
    @Mock private UtilisateurRepository utilisateurRepository;
    @Mock private AnnonceAeroportRepository annonceRepository;

    private FretServices.ExpeditionService expeditions;
    private ExpeditionFret expedition;
    private Clock clock;

    @BeforeEach
    void setUp() {
        clock = Clock.fixed(MAINTENANT, ZoneOffset.UTC);
        expeditions = new FretServices.ExpeditionService(expeditionRepository, compagnieRepository, volRepository,
                historiqueRepository, tacheRepository, notificationService, clock);
        expedition = new ExpeditionFret();
        expedition.setId(1L);
        expedition.setNumeroLta("199-12345678");
        expedition.setStatut(ExpeditionFret.Statut.RECUE);
        expedition.setNature(ExpeditionFret.Nature.GENERAL);
        CompagnieAerienne compagnie = new CompagnieAerienne();
        ReflectionTestUtils.setField(compagnie, "id", 1L);
        compagnie.setNom("Tunisair");
        expedition.setCompagnie(compagnie);
        lenient().when(expeditionRepository.findById(1L)).thenReturn(Optional.of(expedition));
        lenient().when(historiqueRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    private static TacheFret tache(TacheFret.Type type, TacheFret.Statut statut) {
        TacheFret tache = new TacheFret();
        tache.setTypeTache(type);
        tache.setStatut(statut);
        return tache;
    }

    @Test
    void shipmentIsControlledOnlyAfterItsSecurityCheck() {
        when(tacheRepository.findByExpeditionId(1L))
                .thenReturn(List.of(tache(TacheFret.Type.CONTROLE_SURETE, TacheFret.Statut.EN_COURS)));

        assertThatThrownBy(() -> expeditions.changerStatut(1L, new StatutRequest("CONTROLEE", null, null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("contrôle de sûreté");

        when(tacheRepository.findByExpeditionId(1L))
                .thenReturn(List.of(tache(TacheFret.Type.CONTROLE_SURETE, TacheFret.Statut.FAITE)));
        expeditions.changerStatut(1L, new StatutRequest("CONTROLEE", "Poste sûreté", null));
        assertThat(expedition.getStatut()).isEqualTo(ExpeditionFret.Statut.CONTROLEE);
        verify(historiqueRepository).save(any());
    }

    @Test
    void stepsCannotBeSkipped() {
        assertThatThrownBy(() -> expeditions.changerStatut(1L, new StatutRequest("LIVREE", null, null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("RECUE → LIVREE");
    }

    @Test
    void loadingNeedsAFlightThatHasNotLeft() {
        expedition.setStatut(ExpeditionFret.Statut.CONTROLEE);
        assertThatThrownBy(() -> expeditions.changerStatut(1L, new StatutRequest("CHARGEE", null, null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Affectez un vol");

        Vol vol = new Vol();
        vol.setNumeroVol("TU202");
        vol.setStatut(StatutVol.PARTI);
        expedition.setVol(vol);
        assertThatThrownBy(() -> expeditions.changerStatut(1L, new StatutRequest("CHARGEE", null, null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("PARTI");
    }

    @Test
    void blockingNeedsAReasonAndNotifiesTheFreightAgents() {
        assertThatThrownBy(() -> expeditions.changerStatut(1L, new StatutRequest("BLOQUEE", null, " ")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("pourquoi");
        verify(notificationService, never()).notifier(any(), any(), any(), any());

        expeditions.changerStatut(1L, new StatutRequest("BLOQUEE", null, "Colis endommagé"));

        verify(notificationService).notifier(eq("Expédition bloquée : 199-12345678"), eq("Colis endommagé"),
                eq(NotificationAms.Categorie.FRET), eq("AGENT_FRET"));
    }

    @Test
    void dangerousGoodsNeedADeclaration() {
        assertThatThrownBy(() -> expeditions.create(new ExpeditionRequest("199-87654321", 1L, null, "A", "B",
                "Tunis", "Marseille", "DANGEREUX", 2, new BigDecimal("40"), null, false, null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("déclaration");
    }

    @Test
    void notificationIsDeliveredToEveryActiveUserOfTheRole() {
        var notifications = new CommunicationServices.NotificationService(notificationRepository,
                destinataireRepository, utilisateurRepository, clock);
        Utilisateur u1 = new Utilisateur("a@airport.tn", "A", "A");
        Utilisateur u2 = new Utilisateur("b@airport.tn", "B", "B");
        when(notificationRepository.save(any())).thenAnswer(inv -> {
            NotificationAms n = inv.getArgument(0);
            n.setId(7L);
            return n;
        });
        when(notificationRepository.findById(7L)).thenAnswer(inv -> Optional.of(notificationSauvee()));
        when(utilisateurRepository.findActifsAvecRole("AGENT_FRET")).thenReturn(List.of(u1, u2));

        notifications.create(new NotificationRequest("Titre", "Message", "FRET", null, "agent_fret"));

        verify(destinataireRepository, times(2)).save(any(DestinataireNotification.class));
    }

    private static NotificationAms notificationSauvee() {
        NotificationAms n = new NotificationAms();
        n.setId(7L);
        n.setTitre("Titre");
        n.setMessage("Message");
        n.setCategorie(NotificationAms.Categorie.FRET);
        n.setRoleCible("AGENT_FRET");
        n.setDateCreation(LocalDateTime.ofInstant(MAINTENANT, ZoneOffset.UTC));
        return n;
    }

    @Test
    void automaticNotificationToAnEmptyRoleCreatesNothing() {
        var notifications = new CommunicationServices.NotificationService(notificationRepository,
                destinataireRepository, utilisateurRepository, clock);
        when(utilisateurRepository.findActifsAvecRole("PERSONNE")).thenReturn(List.of());

        notifications.notifier("Titre", "Message", NotificationAms.Categorie.SYSTEME, "PERSONNE");

        verify(notificationRepository, never()).save(any());
    }

    @Test
    void activeAnnouncementsAreTheOnesBroadcastNowMostImportantFirst() {
        var annonces = new CommunicationServices.AnnonceService(annonceRepository, volRepository, clock);
        LocalDateTime now = LocalDateTime.ofInstant(MAINTENANT, ZoneOffset.UTC);
        AnnonceAeroport normale = annonce("Info", AnnonceAeroport.Priorite.NORMALE, now.minusHours(1), now.plusHours(1));
        AnnonceAeroport critique = annonce("Alerte", AnnonceAeroport.Priorite.CRITIQUE, now.minusHours(1), now.plusHours(1));
        AnnonceAeroport terminee = annonce("Hier", AnnonceAeroport.Priorite.CRITIQUE, now.minusDays(2), now.minusDays(1));
        when(annonceRepository.findAll()).thenReturn(List.of(normale, terminee, critique));

        assertThat(annonces.actives()).extracting(a -> a.titre()).containsExactly("Alerte", "Info");
    }

    private static AnnonceAeroport annonce(String titre, AnnonceAeroport.Priorite priorite, LocalDateTime debut,
                                           LocalDateTime fin) {
        AnnonceAeroport a = new AnnonceAeroport();
        a.setTitre(titre);
        a.setMessage(titre);
        a.setTypeAnnonce(AnnonceAeroport.Type.INFORMATION);
        a.setPriorite(priorite);
        a.setDebutDiffusion(debut);
        a.setFinDiffusion(fin);
        return a;
    }

    @Test
    void flightOfAnotherAirlineIsRefused() {
        CompagnieAerienne tunisair = new CompagnieAerienne();
        ReflectionTestUtils.setField(tunisair, "id", 1L);
        tunisair.setNom("Tunisair");
        CompagnieAerienne autre = new CompagnieAerienne();
        ReflectionTestUtils.setField(autre, "id", 2L);
        Vol vol = new Vol();
        vol.setNumeroVol("AF2185");
        vol.setCompagnie(autre);
        when(compagnieRepository.findById(1L)).thenReturn(Optional.of(tunisair));
        when(volRepository.findById(9L)).thenReturn(Optional.of(vol));

        assertThatThrownBy(() -> expeditions.create(new ExpeditionRequest("199-87654321", 1L, 9L, "A", "B",
                "Tunis", "Marseille", "GENERAL", 2, new BigDecimal("40"), null, false, null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("AF2185");
    }
}
