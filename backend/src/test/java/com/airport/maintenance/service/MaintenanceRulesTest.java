package com.airport.maintenance.service;

import com.airport.common.crud.ChangementStatutRequest;
import com.airport.common.exception.BusinessRuleException;
import com.airport.communication.service.CommunicationServices.NotificationService;
import com.airport.maintenance.dto.MaintenanceDto.ActionCorrectiveRequest;
import com.airport.maintenance.dto.MaintenanceDto.IncidentRequest;
import com.airport.maintenance.dto.MaintenanceDto.InterventionRequest;
import com.airport.maintenance.entity.ActionCorrective;
import com.airport.maintenance.entity.CategorieIncident;
import com.airport.maintenance.entity.ConstatInspection;
import com.airport.maintenance.entity.Equipement;
import com.airport.maintenance.entity.Gravite;
import com.airport.maintenance.entity.Incident;
import com.airport.maintenance.entity.InspectionAeroport;
import com.airport.maintenance.entity.Intervention;
import com.airport.maintenance.entity.OrdreTravail;
import com.airport.maintenance.entity.PlanMaintenance;
import com.airport.maintenance.repository.ActionCorrectiveRepository;
import com.airport.maintenance.repository.ActionIncidentRepository;
import com.airport.maintenance.repository.CategorieIncidentRepository;
import com.airport.maintenance.repository.ConstatInspectionRepository;
import com.airport.maintenance.repository.EquipementRepository;
import com.airport.maintenance.repository.IncidentRepository;
import com.airport.maintenance.repository.InspectionAeroportRepository;
import com.airport.maintenance.repository.InterventionRepository;
import com.airport.maintenance.repository.OrdreTravailRepository;
import com.airport.maintenance.repository.PieceInterventionRepository;
import com.airport.maintenance.repository.PlanMaintenanceRepository;
import com.airport.operations.repository.TerminalRepository;
import com.airport.rh.entity.Employe;
import com.airport.rh.repository.EmployeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.LocalDate;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Incidents, work orders, interventions, inspections and corrective actions. */
@ExtendWith(MockitoExtension.class)
class MaintenanceRulesTest {

    private static final LocalDateTime MAINTENANT = LocalDateTime.of(2026, 11, 28, 10, 0);

    @Mock private IncidentRepository incidentRepository;
    @Mock private CategorieIncidentRepository categorieRepository;
    @Mock private EquipementRepository equipementRepository;
    @Mock private TerminalRepository terminalRepository;
    @Mock private ActionIncidentRepository actionIncidentRepository;
    @Mock private OrdreTravailRepository ordreRepository;
    @Mock private NotificationService notificationService;
    @Mock private PlanMaintenanceRepository planRepository;
    @Mock private EmployeRepository employeRepository;
    @Mock private InterventionRepository interventionRepository;
    @Mock private PieceInterventionRepository pieceRepository;
    @Mock private InspectionAeroportRepository inspectionRepository;
    @Mock private ConstatInspectionRepository constatRepository;
    @Mock private ActionCorrectiveRepository actionCorrectiveRepository;

    private Clock clock;
    private Equipement tapis;
    private CategorieIncident panne;

    @BeforeEach
    void setUp() {
        clock = Clock.fixed(MAINTENANT.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        tapis = new Equipement();
        tapis.setId(1L);
        tapis.setNom("Tapis bagages n°2");
        tapis.setCode("TAP-T1-02");
        tapis.setStatut(Equipement.Statut.EN_SERVICE);
        panne = new CategorieIncident();
        panne.setId(2L);
        panne.setGraviteDefaut(Gravite.MAJEURE);
        panne.setDelaiResolutionHeures(24);
        lenient().when(incidentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(actionIncidentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(ordreRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    private IncidentServices.IncidentService incidents() {
        return new IncidentServices.IncidentService(incidentRepository, categorieRepository, equipementRepository,
                terminalRepository, actionIncidentRepository, ordreRepository, notificationService, clock);
    }

    private MaintenanceServices.OrdreService ordres() {
        return new MaintenanceServices.OrdreService(ordreRepository, equipementRepository, incidentRepository,
                planRepository, employeRepository, interventionRepository, clock);
    }

    @Test
    void aMajorIncidentGetsAReferenceTheCategorySeverityAndPutsTheEquipmentOutOfOrder() {
        when(categorieRepository.findById(2L)).thenReturn(Optional.of(panne));
        when(equipementRepository.findById(1L)).thenReturn(Optional.of(tapis));
        when(incidentRepository.countByReferenceStartingWith("INC-2026-")).thenReturn(4L);

        var response = incidents().create(new IncidentRequest("Tapis à l'arrêt", "Odeur de brûlé", 2L, null, 1L,
                null, null));

        assertThat(response.reference()).isEqualTo("INC-2026-00005");
        assertThat(response.gravite()).isEqualTo("MAJEURE");
        assertThat(response.statut()).isEqualTo("DECLARE");
        assertThat(tapis.getStatut()).isEqualTo(Equipement.Statut.EN_PANNE);
        verify(actionIncidentRepository).save(any());
        verify(notificationService, never()).notifier(any(), any(), any(), any());
    }

    @Test
    void aCriticalIncidentNotifiesTheTechnicians() {
        when(categorieRepository.findById(2L)).thenReturn(Optional.of(panne));

        incidents().create(new IncidentRequest("Feux éteints", "Seuil 19", 2L, "CRITIQUE", null, null, "Piste"));

        verify(notificationService).notifier(any(), any(), any(), eq("TECHNICIEN"));
    }

    @Test
    void incidentStatusFollowsTheWorkflowAndResolutionNeedsAComment() {
        Incident incident = new Incident();
        incident.setId(7L);
        incident.setCategorie(panne);
        incident.setGravite(Gravite.MAJEURE);
        incident.setDateDeclaration(MAINTENANT.minusHours(2));
        when(incidentRepository.findById(7L)).thenReturn(Optional.of(incident));
        var service = incidents();

        assertThatThrownBy(() -> service.changerStatut(7L, new ChangementStatutRequest("CLOS", null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("ne peut pas passer");
        service.changerStatut(7L, new ChangementStatutRequest("EN_COURS", null));
        assertThatThrownBy(() -> service.changerStatut(7L, new ChangementStatutRequest("RESOLU", " ")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("commentaire");

        service.changerStatut(7L, new ChangementStatutRequest("RESOLU", "Moteur remplacé"));
        assertThat(incident.getStatut()).isEqualTo(Incident.Statut.RESOLU);
        assertThat(incident.getDateResolution()).isEqualTo(MAINTENANT);
    }

    @Test
    void anIncidentIsClosedOnlyWhenItsWorkOrdersAreFinished() {
        Incident incident = new Incident();
        incident.setId(7L);
        incident.setStatut(Incident.Statut.RESOLU);
        incident.setCategorie(panne);
        incident.setDateDeclaration(MAINTENANT.minusDays(1));
        when(incidentRepository.findById(7L)).thenReturn(Optional.of(incident));
        OrdreTravail ordre = new OrdreTravail();
        ordre.setStatut(OrdreTravail.Statut.EN_COURS);
        when(ordreRepository.findByIncidentId(7L)).thenReturn(List.of(ordre));

        assertThatThrownBy(() -> incidents().changerStatut(7L, new ChangementStatutRequest("CLOS", null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("pas terminé");
    }

    @Test
    void finishingAPreventiveOrderPutsTheEquipmentBackInServiceAndMovesThePlan() {
        PlanMaintenance plan = new PlanMaintenance();
        plan.setFrequenceJours(30);
        OrdreTravail ordre = new OrdreTravail();
        ordre.setId(3L);
        ordre.setEquipement(tapis);
        ordre.setPlan(plan);
        ordre.setNumero("OT-2026-00003");
        ordre.setTypeOrdre(OrdreTravail.Type.PREVENTIF);
        ordre.setPriorite(OrdreTravail.Priorite.NORMALE);
        ordre.setDateCreation(MAINTENANT.minusDays(2));
        ordre.setStatut(OrdreTravail.Statut.EN_COURS);
        tapis.setStatut(Equipement.Statut.EN_MAINTENANCE);
        when(ordreRepository.findById(3L)).thenReturn(Optional.of(ordre));
        when(ordreRepository.findByEquipementId(1L)).thenReturn(List.of(ordre));
        Intervention ouverte = new Intervention();
        ouverte.setDateDebut(MAINTENANT.minusHours(3));
        when(interventionRepository.findByOrdreId(3L)).thenReturn(List.of(ouverte));
        var service = ordres();

        assertThatThrownBy(() -> service.changerStatut(3L, new ChangementStatutRequest("TERMINE", null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("pas terminée");

        ouverte.setDateFin(MAINTENANT.minusHours(1));
        service.changerStatut(3L, new ChangementStatutRequest("TERMINE", null));
        assertThat(tapis.getStatut()).isEqualTo(Equipement.Statut.EN_SERVICE);
        assertThat(tapis.getDateDerniereMaintenance()).isEqualTo(MAINTENANT.toLocalDate());
        assertThat(plan.getProchaineEcheance()).isEqualTo(MAINTENANT.toLocalDate().plusDays(30));
    }

    @Test
    void aTechnicianIsNeverOnTwoInterventionsAtOnce() {
        Employe technicien = new Employe();
        technicien.setId(9L);
        technicien.setNom("Jaziri");
        technicien.setPrenom("Mehdi");
        when(employeRepository.findById(9L)).thenReturn(Optional.of(technicien));
        OrdreTravail ordre = new OrdreTravail();
        ordre.setId(3L);
        ordre.setNumero("OT-2026-00003");
        ordre.setEquipement(tapis);
        ordre.setStatut(OrdreTravail.Statut.PLANIFIE);
        ordre.setDateCreation(MAINTENANT.minusDays(1));
        when(ordreRepository.findById(3L)).thenReturn(Optional.of(ordre));
        Intervention enCours = new Intervention();
        enCours.setId(1L);
        enCours.setOrdre(ordre);
        enCours.setDateDebut(MAINTENANT.minusHours(1)); // still going on (no end)
        when(interventionRepository.findByTechnicienId(9L)).thenReturn(List.of(enCours));
        var service = new MaintenanceServices.InterventionService(interventionRepository, ordreRepository,
                employeRepository, pieceRepository, ordres());

        assertThatThrownBy(() -> service.create(new InterventionRequest(3L, 9L, MAINTENANT, null, null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("intervient déjà");
    }

    @Test
    void anInspectionIsClosedOnlyWhenItsMajorFindingsHaveDoneActions() {
        InspectionAeroport inspection = new InspectionAeroport();
        inspection.setId(4L);
        inspection.setStatut(InspectionAeroport.Statut.REALISEE);
        inspection.setReference("INS-2026-00002");
        inspection.setTypeInspection(InspectionAeroport.Type.INCENDIE);
        inspection.setDateInspection(MAINTENANT.toLocalDate().minusDays(1));
        when(inspectionRepository.findById(4L)).thenReturn(Optional.of(inspection));
        ConstatInspection majeur = new ConstatInspection();
        majeur.setId(5L);
        majeur.setDescription("Issue de secours encombrée");
        majeur.setGravite(Gravite.MAJEURE);
        when(constatRepository.findByInspectionId(4L)).thenReturn(List.of(majeur));
        when(actionCorrectiveRepository.findByConstatId(5L)).thenReturn(List.of());
        var service = new InspectionServices.InspectionService(inspectionRepository, terminalRepository,
                constatRepository, actionCorrectiveRepository, clock);

        assertThatThrownBy(() -> service.changerStatut(4L, new ChangementStatutRequest("CLOTUREE", "RAS")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("pas d'action corrective");

        ActionCorrective action = new ActionCorrective();
        action.setStatut(ActionCorrective.Statut.VERIFIEE);
        when(actionCorrectiveRepository.findByConstatId(5L)).thenReturn(List.of(action));
        service.changerStatut(4L, new ChangementStatutRequest("CLOTUREE", "Conforme après correction"));
        assertThat(inspection.getStatut()).isEqualTo(InspectionAeroport.Statut.CLOTUREE);
    }

    @Test
    void aCorrectiveActionComesFromExactlyOneOriginAndIsNotDueInThePast() {
        var service = new InspectionServices.ActionCorrectiveService(actionCorrectiveRepository, constatRepository,
                incidentRepository, clock);
        LocalDate demain = MAINTENANT.toLocalDate().plusDays(1);

        assertThatThrownBy(() -> service.create(new ActionCorrectiveRequest(null, null, "Réparer", "Équipe", demain)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("un seul");

        Incident incident = new Incident();
        incident.setStatut(Incident.Statut.EN_COURS);
        when(incidentRepository.findById(7L)).thenReturn(Optional.of(incident));
        assertThatThrownBy(() -> service.create(new ActionCorrectiveRequest(null, 7L, "Réparer", "Équipe",
                demain.minusDays(5))))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("passé");
    }
}
