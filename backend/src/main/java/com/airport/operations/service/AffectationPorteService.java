package com.airport.operations.service;

import com.airport.operations.entity.AffectationPorteVol;
import com.airport.operations.entity.PorteEmbarquement;
import com.airport.operations.entity.StatutRessource;
import com.airport.operations.entity.Vol;
import com.airport.operations.repository.AffectationPorteVolRepository;
import com.airport.operations.repository.PorteEmbarquementRepository;
import com.airport.operations.repository.VolRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Gate assignments. Default window: from 60 minutes before departure until departure
 * (boarding time). Two flights cannot use the same gate on overlapping slots.
 */
@Service
public class AffectationPorteService extends AffectationVolService<AffectationPorteVol, PorteEmbarquement> {

    static final long MINUTES_AVANT_DEPART = 60;

    private final AffectationPorteVolRepository repository;
    private final PorteEmbarquementRepository porteRepository;

    public AffectationPorteService(VolRepository volRepository, AffectationPorteVolRepository repository,
                                   PorteEmbarquementRepository porteRepository) {
        super(volRepository);
        this.repository = repository;
        this.porteRepository = porteRepository;
    }

    @Override protected JpaRepository<AffectationPorteVol, Long> repository() { return repository; }
    @Override protected String resourceName() { return "Affectation de porte"; }
    @Override protected AffectationPorteVol newEntity() { return new AffectationPorteVol(); }
    @Override protected String libelleRessource() { return "La porte"; }
    @Override protected PorteEmbarquement ressource(Long id) { return trouver(porteRepository, id, "Porte"); }
    @Override protected Long idRessource(PorteEmbarquement porte) { return porte.getId(); }
    @Override protected String codeRessource(PorteEmbarquement porte) { return porte.getCode(); }
    @Override protected StatutRessource statutRessource(PorteEmbarquement porte) { return porte.getStatut(); }
    @Override protected Vol vol(AffectationPorteVol a) { return a.getVol(); }
    @Override protected PorteEmbarquement ressourceDe(AffectationPorteVol a) { return a.getPorte(); }
    @Override protected List<AffectationPorteVol> tous() { return repository.findAllWithDetails(); }

    @Override
    protected void lier(AffectationPorteVol affectation, Vol vol, PorteEmbarquement porte) {
        affectation.setVol(vol);
        affectation.setPorte(porte);
    }

    @Override
    protected boolean chevauchement(Long ressourceId, LocalDateTime debut, LocalDateTime fin, Long exclureId) {
        return repository.chevauchement(ressourceId, debut, fin, exclureId);
    }

    @Override
    protected LocalDateTime[] fenetreParDefaut(Vol vol) {
        LocalDateTime depart = vol.getDateHeureDepart();
        return new LocalDateTime[] {depart.minusMinutes(MINUTES_AVANT_DEPART), depart};
    }
}
