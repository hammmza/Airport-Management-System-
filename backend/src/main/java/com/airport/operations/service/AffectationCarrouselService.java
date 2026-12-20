package com.airport.operations.service;

import com.airport.operations.entity.AffectationCarrouselVol;
import com.airport.operations.entity.CarrouselBagage;
import com.airport.operations.entity.StatutRessource;
import com.airport.operations.entity.Vol;
import com.airport.operations.repository.AffectationCarrouselVolRepository;
import com.airport.operations.repository.CarrouselBagageRepository;
import com.airport.operations.repository.VolRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/** Baggage carousel assignments. Default window: from arrival to 45 min after arrival. */
@Service
public class AffectationCarrouselService
        extends AffectationVolService<AffectationCarrouselVol, CarrouselBagage> {

    private final AffectationCarrouselVolRepository repository;
    private final CarrouselBagageRepository carrouselRepository;

    public AffectationCarrouselService(VolRepository volRepository, AffectationCarrouselVolRepository repository,
                                       CarrouselBagageRepository carrouselRepository) {
        super(volRepository);
        this.repository = repository;
        this.carrouselRepository = carrouselRepository;
    }

    @Override protected JpaRepository<AffectationCarrouselVol, Long> repository() { return repository; }
    @Override protected String resourceName() { return "Affectation de carrousel"; }
    @Override protected AffectationCarrouselVol newEntity() { return new AffectationCarrouselVol(); }
    @Override protected String libelleRessource() { return "Le carrousel"; }
    @Override protected CarrouselBagage ressource(Long id) { return trouver(carrouselRepository, id, "Carrousel"); }
    @Override protected Long idRessource(CarrouselBagage c) { return c.getId(); }
    @Override protected String codeRessource(CarrouselBagage c) { return c.getCode(); }
    @Override protected StatutRessource statutRessource(CarrouselBagage c) { return c.getStatut(); }
    @Override protected Vol vol(AffectationCarrouselVol a) { return a.getVol(); }
    @Override protected CarrouselBagage ressourceDe(AffectationCarrouselVol a) { return a.getCarrousel(); }
    @Override protected List<AffectationCarrouselVol> tous() { return repository.findAllWithDetails(); }

    @Override
    protected void lier(AffectationCarrouselVol affectation, Vol vol, CarrouselBagage carrousel) {
        affectation.setVol(vol);
        affectation.setCarrousel(carrousel);
    }

    @Override
    protected boolean chevauchement(Long ressourceId, LocalDateTime debut, LocalDateTime fin, Long exclureId) {
        return repository.chevauchement(ressourceId, debut, fin, exclureId);
    }

    @Override
    protected LocalDateTime[] fenetreParDefaut(Vol vol) {
        LocalDateTime arrivee = vol.getDateHeureArrivee();
        return new LocalDateTime[] {arrivee, arrivee.plusMinutes(45)};
    }
}
