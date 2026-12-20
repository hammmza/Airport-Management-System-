package com.airport.operations.service;

import com.airport.operations.entity.AffectationComptoirVol;
import com.airport.operations.entity.ComptoirEnregistrement;
import com.airport.operations.entity.StatutRessource;
import com.airport.operations.entity.Vol;
import com.airport.operations.repository.AffectationComptoirVolRepository;
import com.airport.operations.repository.ComptoirEnregistrementRepository;
import com.airport.operations.repository.VolRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/** Check-in counter assignments. Default window: 3 h to 45 min before departure. */
@Service
public class AffectationComptoirService
        extends AffectationVolService<AffectationComptoirVol, ComptoirEnregistrement> {

    private final AffectationComptoirVolRepository repository;
    private final ComptoirEnregistrementRepository comptoirRepository;

    public AffectationComptoirService(VolRepository volRepository, AffectationComptoirVolRepository repository,
                                      ComptoirEnregistrementRepository comptoirRepository) {
        super(volRepository);
        this.repository = repository;
        this.comptoirRepository = comptoirRepository;
    }

    @Override protected JpaRepository<AffectationComptoirVol, Long> repository() { return repository; }
    @Override protected String resourceName() { return "Affectation de comptoir"; }
    @Override protected AffectationComptoirVol newEntity() { return new AffectationComptoirVol(); }
    @Override protected String libelleRessource() { return "Le comptoir"; }
    @Override protected ComptoirEnregistrement ressource(Long id) { return trouver(comptoirRepository, id, "Comptoir"); }
    @Override protected Long idRessource(ComptoirEnregistrement c) { return c.getId(); }
    @Override protected String codeRessource(ComptoirEnregistrement c) { return c.getCode(); }
    @Override protected StatutRessource statutRessource(ComptoirEnregistrement c) { return c.getStatut(); }
    @Override protected Vol vol(AffectationComptoirVol a) { return a.getVol(); }
    @Override protected ComptoirEnregistrement ressourceDe(AffectationComptoirVol a) { return a.getComptoir(); }
    @Override protected List<AffectationComptoirVol> tous() { return repository.findAllWithDetails(); }

    @Override
    protected void lier(AffectationComptoirVol affectation, Vol vol, ComptoirEnregistrement comptoir) {
        affectation.setVol(vol);
        affectation.setComptoir(comptoir);
    }

    @Override
    protected boolean chevauchement(Long ressourceId, LocalDateTime debut, LocalDateTime fin, Long exclureId) {
        return repository.chevauchement(ressourceId, debut, fin, exclureId);
    }

    @Override
    protected LocalDateTime[] fenetreParDefaut(Vol vol) {
        LocalDateTime depart = vol.getDateHeureDepart();
        return new LocalDateTime[] {depart.minusHours(3), depart.minusMinutes(45)};
    }
}
