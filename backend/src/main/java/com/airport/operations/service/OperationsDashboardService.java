package com.airport.operations.service;

import com.airport.common.crud.Indicateur;
import com.airport.operations.entity.Avion;
import com.airport.operations.entity.StatutRessource;
import com.airport.operations.entity.StatutVol;
import com.airport.operations.entity.TacheSol;
import com.airport.operations.entity.Vol;
import com.airport.operations.repository.AvionRepository;
import com.airport.operations.repository.PorteEmbarquementRepository;
import com.airport.operations.repository.TacheSolRepository;
import com.airport.operations.repository.VolRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/** Figures of the "Vols du jour" page: GET /api/operations/tableau-de-bord. */
@Service
@Transactional(readOnly = true)
public class OperationsDashboardService {

    private final VolRepository volRepository;
    private final AvionRepository avionRepository;
    private final PorteEmbarquementRepository porteRepository;
    private final TacheSolRepository tacheRepository;
    private final Clock clock;

    public OperationsDashboardService(VolRepository volRepository, AvionRepository avionRepository,
                                      PorteEmbarquementRepository porteRepository,
                                      TacheSolRepository tacheRepository, Clock clock) {
        this.volRepository = volRepository;
        this.avionRepository = avionRepository;
        this.porteRepository = porteRepository;
        this.tacheRepository = tacheRepository;
        this.clock = clock;
    }

    public List<Indicateur> indicateurs() {
        LocalDate aujourdhui = LocalDate.now(clock);
        List<Vol> volsDuJour = volRepository.findAllWithDetails().stream()
                .filter(v -> v.getDateHeureDepart().toLocalDate().equals(aujourdhui))
                .toList();
        long retardes = volsDuJour.stream().filter(v -> v.getStatut() == StatutVol.RETARDE).count();
        long annules = volsDuJour.stream().filter(v -> v.getStatut() == StatutVol.ANNULE).count();
        long partis = volsDuJour.stream()
                .filter(v -> v.getStatut() == StatutVol.PARTI || v.getStatut() == StatutVol.ARRIVE).count();

        List<Avion> avions = avionRepository.findAll();
        long enService = avions.stream().filter(a -> a.getStatut() == Avion.Statut.EN_SERVICE).count();
        long portesTotal = porteRepository.count();
        long portesDispo = porteRepository.findAll().stream()
                .filter(p -> p.getStatut() == StatutRessource.DISPONIBLE).count();
        long tachesEnCours = tacheRepository.findAll().stream()
                .filter(t -> t.getStatut() == TacheSol.Statut.EN_COURS).count();

        return List.of(
                Indicateur.of("Vols du jour", volsDuJour.size(), partis + " parti(s) ou arrivé(s)", "info"),
                Indicateur.of("Vols retardés", retardes, "aujourd'hui", retardes > 0 ? "warning" : "success"),
                Indicateur.of("Vols annulés", annules, "aujourd'hui", annules > 0 ? "danger" : "success"),
                Indicateur.of("Avions en service", enService, "sur " + avions.size(), "neutral"),
                Indicateur.of("Portes disponibles", portesDispo, "sur " + portesTotal, "neutral"),
                Indicateur.of("Tâches au sol en cours", tachesEnCours, "assistance au sol", "info"));
    }
}
