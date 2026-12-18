package com.airport.operations.service;

import com.airport.common.exception.BusinessRuleException;
import com.airport.common.util.Periodes;
import com.airport.operations.dto.AffectationDto.HangarRequest;
import com.airport.operations.dto.AffectationDto.VolRessourceRequest;
import com.airport.operations.entity.AffectationHangar;
import com.airport.operations.entity.AffectationPorteVol;
import com.airport.operations.entity.Avion;
import com.airport.operations.entity.Hangar;
import com.airport.operations.entity.PorteEmbarquement;
import com.airport.operations.entity.StatutRessource;
import com.airport.operations.entity.StatutVol;
import com.airport.operations.entity.Vol;
import com.airport.operations.repository.AffectationHangarRepository;
import com.airport.operations.repository.AffectationPorteVolRepository;
import com.airport.operations.repository.AvionRepository;
import com.airport.operations.repository.HangarRepository;
import com.airport.operations.repository.PorteEmbarquementRepository;
import com.airport.operations.repository.VolRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

/** "No overlap" rules of gates and hangars, and the shared period helper. */
@ExtendWith(MockitoExtension.class)
class CreneauxRulesTest {

    private static final LocalDateTime DEPART = LocalDateTime.of(2026, 11, 30, 10, 0);

    @Mock private VolRepository volRepository;
    @Mock private AffectationPorteVolRepository affectationPorteRepository;
    @Mock private PorteEmbarquementRepository porteRepository;
    @Mock private AffectationHangarRepository affectationHangarRepository;
    @Mock private HangarRepository hangarRepository;
    @Mock private AvionRepository avionRepository;

    private AffectationPorteService porteService;
    private PorteEmbarquement porteA1;
    private Vol vol;

    @BeforeEach
    void setUp() {
        porteService = new AffectationPorteService(volRepository, affectationPorteRepository, porteRepository);

        vol = new Vol();
        ReflectionTestUtils.setField(vol, "id", 1L);
        vol.setNumeroVol("TU712");
        vol.setDateHeureDepart(DEPART);
        vol.setDateHeureArrivee(DEPART.plusHours(2));

        porteA1 = new PorteEmbarquement();
        porteA1.setId(5L);
        porteA1.setCode("A1");

        lenient().when(volRepository.findById(1L)).thenReturn(Optional.of(vol));
        lenient().when(porteRepository.findById(5L)).thenReturn(Optional.of(porteA1));
        lenient().when(affectationPorteRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void periodsThatTouchDoNotOverlap() {
        LocalDateTime h10 = DEPART;
        assertThat(Periodes.chevauchent(h10, h10.plusHours(1), h10.plusHours(1), h10.plusHours(2))).isFalse();
        assertThat(Periodes.chevauchent(h10, h10.plusHours(1), h10.plusMinutes(59), h10.plusHours(2))).isTrue();
        assertThat(Periodes.chevauchent(h10, h10.plusHours(3), h10.plusHours(1), h10.plusHours(2))).isTrue();
    }

    @Test
    void gateGetsTheDefaultBoardingWindow() {
        when(affectationPorteRepository.chevauchement(anyLong(), any(), any(), anyLong())).thenReturn(false);

        var response = porteService.create(new VolRessourceRequest(1L, 5L, null, null));

        assertThat(response.debut()).isEqualTo(DEPART.minusMinutes(60));
        assertThat(response.fin()).isEqualTo(DEPART);
        assertThat(response.ressourceCode()).isEqualTo("A1");
    }

    @Test
    void gateCannotHaveTwoFlightsOnOverlappingSlots() {
        when(affectationPorteRepository.chevauchement(eq(5L), eq(DEPART.minusMinutes(60)), eq(DEPART), eq(-1L)))
                .thenReturn(true);

        assertThatThrownBy(() -> porteService.create(new VolRessourceRequest(1L, 5L, null, null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("La porte A1");
    }

    @Test
    void editingAnAssignmentDoesNotConflictWithItself() {
        AffectationPorteVol existante = new AffectationPorteVol();
        existante.setId(9L);
        when(affectationPorteRepository.findById(9L)).thenReturn(Optional.of(existante));
        when(affectationPorteRepository.chevauchement(eq(5L), any(), any(), eq(9L))).thenReturn(false);

        var response = porteService.update(9L, new VolRessourceRequest(1L, 5L, null, null));

        assertThat(response.id()).isEqualTo(9L);
    }

    @Test
    void gateUnderMaintenanceIsRefused() {
        porteA1.setStatut(StatutRessource.EN_MAINTENANCE);

        assertThatThrownBy(() -> porteService.create(new VolRessourceRequest(1L, 5L, null, null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("n'est pas disponible");
    }

    @Test
    void cancelledFlightGetsNoGate() {
        vol.setStatut(StatutVol.ANNULE);

        assertThatThrownBy(() -> porteService.create(new VolRessourceRequest(1L, 5L, null, null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("annulé");
    }

    @Test
    void slotEndMustBeAfterStart() {
        assertThatThrownBy(() -> porteService.create(new VolRessourceRequest(1L, 5L, DEPART, DEPART)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("la fin doit être après le début");
    }

    @Test
    void fullHangarRefusesAnotherAircraft() {
        AffectationHangarService hangarService =
                new AffectationHangarService(affectationHangarRepository, hangarRepository, avionRepository);
        Hangar h2 = new Hangar();
        h2.setId(2L);
        h2.setCode("H2");
        h2.setCapaciteAvions(1);
        Avion avion = new Avion();
        avion.setId(3L);
        avion.setImmatriculation("TS-IOR");
        when(hangarRepository.findById(2L)).thenReturn(Optional.of(h2));
        when(avionRepository.findById(3L)).thenReturn(Optional.of(avion));
        when(affectationHangarRepository.occupation(eq(2L), any(), any(), eq(-1L))).thenReturn(1L);

        assertThatThrownBy(() -> hangarService.create(
                new HangarRequest(2L, 3L, DEPART, DEPART.plusDays(1), "Visite A")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("complet");
        assertThat(new AffectationHangar().getId()).isNull();
    }
}
