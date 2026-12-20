package com.airport.parking.service;

import com.airport.common.crud.CrudService;
import com.airport.common.exception.BusinessRuleException;
import com.airport.common.util.Enums;
import com.airport.common.util.Textes;
import com.airport.parking.dto.TransportDto.AcceptationRequest;
import com.airport.parking.dto.TransportDto.DemandeRequest;
import com.airport.parking.dto.TransportDto.DemandeResponse;
import com.airport.parking.entity.ConducteurTransport;
import com.airport.parking.entity.DemandeTransport;
import com.airport.parking.entity.VehiculeTransport;
import com.airport.parking.repository.ConducteurTransportRepository;
import com.airport.parking.repository.DemandeTransportRepository;
import com.airport.parking.repository.VehiculeTransportRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * Ride requests (taxi, ride, adapted transport). A request is created NOUVELLE, then:
 *  - accepted with a vehicle and a driver that are free on [time, time + estimated duration]
 *    and have enough seats (DisponibiliteTransport);
 *  - or refused with a reason;
 *  - an accepted ride is finally marked TERMINEE.
 * Only a new request can be modified.
 */
@Service
public class DemandeTransportService extends CrudService<DemandeTransport, DemandeRequest, DemandeResponse> {

    private final DemandeTransportRepository repository;
    private final VehiculeTransportRepository vehiculeRepository;
    private final ConducteurTransportRepository conducteurRepository;
    private final DisponibiliteTransport disponibilite;

    public DemandeTransportService(DemandeTransportRepository repository,
                                   VehiculeTransportRepository vehiculeRepository,
                                   ConducteurTransportRepository conducteurRepository,
                                   DisponibiliteTransport disponibilite) {
        this.repository = repository;
        this.vehiculeRepository = vehiculeRepository;
        this.conducteurRepository = conducteurRepository;
        this.disponibilite = disponibilite;
    }

    @Override protected JpaRepository<DemandeTransport, Long> repository() { return repository; }
    @Override protected String resourceName() { return "Demande de transport"; }
    @Override protected DemandeTransport newEntity() { return new DemandeTransport(); }
    @Override protected Sort sort() { return Sort.by("dateHeureSouhaitee"); }

    @Override
    protected List<DemandeTransport> search(Map<String, String> filters) {
        String statut = filter(filters, "statut");
        return repository.findAll(sort()).stream()
                .filter(d -> statut == null || d.getStatut().name().equals(statut))
                .toList();
    }

    @Override
    protected void apply(DemandeRequest request, DemandeTransport demande) {
        if (demande.getId() != null && demande.getStatut() != DemandeTransport.Statut.NOUVELLE) {
            throw new BusinessRuleException("Seule une demande nouvelle peut être modifiée.");
        }
        demande.setDemandeurNom(request.demandeurNom().trim());
        demande.setDemandeurTelephone(request.demandeurTelephone().trim());
        demande.setTypeTransport(Enums.required(DemandeTransport.Type.class, request.typeTransport(), "Type"));
        demande.setAdressePriseEnCharge(request.adressePriseEnCharge().trim());
        demande.setDestination(request.destination().trim());
        demande.setDateHeureSouhaitee(request.dateHeureSouhaitee());
        demande.setDureeEstimeeMinutes(request.dureeEstimeeMinutes() != null ? request.dureeEstimeeMinutes() : 60);
        demande.setNombrePassagers(request.nombrePassagers() != null ? request.nombrePassagers() : 1);
        demande.setCommentaire(Textes.nettoyer(request.commentaire()));
    }

    /** POST /api/transports/demandes/{id}/acceptation  { vehiculeId, conducteurId } */
    @Transactional
    public DemandeResponse accepter(Long id, AcceptationRequest request) {
        DemandeTransport demande = findEntity(id);
        if (demande.getStatut() != DemandeTransport.Statut.NOUVELLE) {
            throw new BusinessRuleException("Cette demande a déjà été traitée.");
        }
        VehiculeTransport vehicule = trouver(vehiculeRepository, request.vehiculeId(), "Véhicule");
        ConducteurTransport conducteur = trouver(conducteurRepository, request.conducteurId(), "Conducteur");
        if (vehicule.getCapacite() < demande.getNombrePassagers()) {
            throw new BusinessRuleException("Le véhicule n'a que " + vehicule.getCapacite() + " places pour "
                    + demande.getNombrePassagers() + " passagers.");
        }
        disponibilite.verifier(vehicule, conducteur, demande.getDateHeureSouhaitee(), demande.finEstimee(),
                -1L, demande.getId());
        demande.setVehicule(vehicule);
        demande.setConducteur(conducteur);
        demande.setStatut(DemandeTransport.Statut.ACCEPTEE);
        return toResponse(demande);
    }

    /** POST /api/transports/demandes/{id}/refus  { commentaire } */
    @Transactional
    public DemandeResponse refuser(Long id, String motif) {
        DemandeTransport demande = findEntity(id);
        if (demande.getStatut() != DemandeTransport.Statut.NOUVELLE) {
            throw new BusinessRuleException("Cette demande a déjà été traitée.");
        }
        String raison = Textes.nettoyer(motif);
        if (raison == null) {
            throw new BusinessRuleException("Un refus doit être motivé.");
        }
        demande.setStatut(DemandeTransport.Statut.REFUSEE);
        demande.setCommentaire(raison);
        return toResponse(demande);
    }

    /** POST /api/transports/demandes/{id}/fin */
    @Transactional
    public DemandeResponse terminer(Long id) {
        DemandeTransport demande = findEntity(id);
        if (demande.getStatut() != DemandeTransport.Statut.ACCEPTEE) {
            throw new BusinessRuleException("Seule une course acceptée peut être terminée.");
        }
        demande.setStatut(DemandeTransport.Statut.TERMINEE);
        return toResponse(demande);
    }

    @Override
    protected DemandeResponse toResponse(DemandeTransport entity) {
        return DemandeResponse.from(entity);
    }
}
