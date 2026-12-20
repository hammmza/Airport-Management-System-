package com.airport.operations.service;

import com.airport.common.crud.ChangementStatutRequest;
import com.airport.common.exception.BusinessRuleException;
import com.airport.operations.dto.VolAdminDto.Request;
import com.airport.operations.entity.Avion;
import com.airport.operations.entity.CompagnieAerienne;
import com.airport.operations.entity.ModeleAvion;
import com.airport.operations.entity.MouvementVol;
import com.airport.operations.entity.StatutVol;
import com.airport.operations.entity.Vol;
import com.airport.operations.repository.AffectationPorteVolRepository;
import com.airport.operations.repository.AvionRepository;
import com.airport.operations.repository.CompagnieAerienneRepository;
import com.airport.operations.repository.MouvementVolRepository;
import com.airport.operations.repository.VolRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Rules of the flights managed by operations (no database: repositories are mocks). */
@ExtendWith(MockitoExtension.class)
class VolAdminServiceTest {

    private static final LocalDateTime MAINTENANT = LocalDateTime.of(2026, 11, 28, 10, 0);
    private static final LocalDateTime DEPART = LocalDateTime.of(2026, 11, 30, 8, 0);
    private static final LocalDateTime ARRIVEE = DEPART.plusHours(2);

    @Mock private VolRepository volRepository;
    @Mock private CompagnieAerienneRepository compagnieRepository;
    @Mock private AvionRepository avionRepository;
    @Mock private MouvementVolRepository mouvementRepository;
    @Mock private AffectationPorteVolRepository affectationPorteRepository;

    private VolAdminService service;
    private CompagnieAerienne tunisair;
    private Avion avion;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(MAINTENANT.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        service = new VolAdminService(volRepository, compagnieRepository, avionRepository, mouvementRepository,
                affectationPorteRepository, clock);

        tunisair = new CompagnieAerienne();
        ReflectionTestUtils.setField(tunisair, "id", 1L);
        tunisair.setNom("Tunisair");
        tunisair.setCodeIata("TU");

        ModeleAvion a320 = new ModeleAvion();
        a320.setCapaciteEconomique(162);
        a320.setCapaciteAffaires(18);
        avion = new Avion();
        avion.setId(10L);
        avion.setImmatriculation("TS-IMW");
        avion.setModele(a320);
        avion.setCompagnie(tunisair);

        lenient().when(compagnieRepository.findById(1L)).thenReturn(Optional.of(tunisair));
        lenient().when(avionRepository.findById(10L)).thenReturn(Optional.of(avion));
        lenient().when(volRepository.save(any(Vol.class))).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(affectationPorteRepository.findFirstByVolIdOrderByDebutDesc(anyLong()))
                .thenReturn(Optional.empty());
    }

    private Request request(LocalDateTime depart, LocalDateTime arrivee, Long avionId, int capacite) {
        return new Request("TU712", 1L, avionId, "Tunis-Carthage", "Paris-Orly", depart, arrivee, capacite);
    }

    private Vol vol(long id, StatutVol statut) {
        Vol vol = new Vol();
        ReflectionTestUtils.setField(vol, "id", id);
        vol.setNumeroVol("TU712");
        vol.setCompagnie(tunisair);
        vol.setDateHeureDepart(DEPART);
        vol.setDateHeureArrivee(ARRIVEE);
        vol.setCapacite(180);
        vol.setStatut(statut);
        return vol;
    }

    @Test
    void arrivalMustBeAfterDeparture() {
        assertThatThrownBy(() -> service.create(request(DEPART, DEPART.minusHours(1), null, 150)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("après le départ");
    }

    @Test
    void flightCannotLastMoreThan20Hours() {
        assertThatThrownBy(() -> VolAdminService.verifierHoraires(DEPART, DEPART.plusHours(21)))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void capacityCannotExceedTheAircraftSeats() {
        assertThatThrownBy(() -> service.create(request(DEPART, ARRIVEE, 10L, 200)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("180 sièges");
    }

    @Test
    void aircraftOfAnotherAirlineIsRefused() {
        CompagnieAerienne autre = new CompagnieAerienne();
        ReflectionTestUtils.setField(autre, "id", 2L);
        avion.setCompagnie(autre);

        assertThatThrownBy(() -> service.create(request(DEPART, ARRIVEE, 10L, 150)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("n'appartient pas");
    }

    @Test
    void aircraftInMaintenanceIsRefused() {
        avion.setStatut(Avion.Statut.EN_MAINTENANCE);

        assertThatThrownBy(() -> service.create(request(DEPART, ARRIVEE, 10L, 150)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("n'est pas en service");
    }

    @Test
    void aircraftCannotFlyTwoIncompatibleFlights() {
        Vol autre = vol(5L, StatutVol.PROGRAMME);
        autre.setNumeroVol("TU514");
        // The period searched is widened by the 45 min rotation on each side.
        when(volRepository.volsIncompatibles(eq(10L), eq(DEPART.minusMinutes(45)), eq(ARRIVEE.plusMinutes(45)),
                eq(-1L))).thenReturn(List.of(autre));

        assertThatThrownBy(() -> service.create(request(DEPART, ARRIVEE, 10L, 150)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("TU514")
                .hasMessageContaining("45 min");
    }

    @Test
    void validFlightIsCreatedAndLogged() {
        when(volRepository.volsIncompatibles(anyLong(), any(), any(), anyLong())).thenReturn(List.of());
        when(volRepository.save(any(Vol.class))).thenAnswer(inv -> {
            Vol saved = inv.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 42L);
            return saved;
        });
        when(volRepository.findById(42L)).thenAnswer(inv -> Optional.of(vol(42L, StatutVol.PROGRAMME)));

        var response = service.create(request(DEPART, ARRIVEE, 10L, 150));

        assertThat(response.avionImmatriculation()).isEqualTo("TS-IMW");
        ArgumentCaptor<MouvementVol> mouvement = ArgumentCaptor.forClass(MouvementVol.class);
        verify(mouvementRepository).save(mouvement.capture());
        assertThat(mouvement.getValue().getTypeMouvement()).isEqualTo(MouvementVol.Type.CREATION);
    }

    @Test
    void capacityCannotChangeOnceSeatsExist() {
        Vol existant = vol(7L, StatutVol.PROGRAMME);
        when(volRepository.findById(7L)).thenReturn(Optional.of(existant));
        when(volRepository.countSieges(7L)).thenReturn(180L);

        assertThatThrownBy(() -> service.update(7L, request(DEPART, ARRIVEE, null, 150)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("capacité");
    }

    @Test
    void statusFollowsTheAllowedTransitionsAndIsLogged() {
        Vol existant = vol(7L, StatutVol.EMBARQUEMENT);
        when(volRepository.findById(7L)).thenReturn(Optional.of(existant));

        var response = service.changerStatut(7L, new ChangementStatutRequest("PARTI", null));

        assertThat(response.statut()).isEqualTo("PARTI");
        assertThat(existant.getDateHeureDepartReelle()).isEqualTo(MAINTENANT);
        verify(mouvementRepository).save(any(MouvementVol.class));
    }

    @Test
    void finalStatusCannotChange() {
        when(volRepository.findById(7L)).thenReturn(Optional.of(vol(7L, StatutVol.ANNULE)));

        assertThatThrownBy(() -> service.changerStatut(7L, new ChangementStatutRequest("PROGRAMME", null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("ANNULE");
    }

    @Test
    void flightWithReservationsCannotBeDeleted() {
        when(volRepository.findById(7L)).thenReturn(Optional.of(vol(7L, StatutVol.PROGRAMME)));
        when(volRepository.countReservations(7L)).thenReturn(3L);

        assertThatThrownBy(() -> service.delete(7L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("réservations");
    }

    @Test
    void transitionsTable() {
        assertThat(StatutVol.PROGRAMME.peutPasserA(StatutVol.RETARDE)).isTrue();
        assertThat(StatutVol.PROGRAMME.peutPasserA(StatutVol.PARTI)).isFalse();
        assertThat(StatutVol.PARTI.peutPasserA(StatutVol.ARRIVE)).isTrue();
        assertThat(StatutVol.ARRIVE.peutPasserA(StatutVol.PARTI)).isFalse();
    }
}
