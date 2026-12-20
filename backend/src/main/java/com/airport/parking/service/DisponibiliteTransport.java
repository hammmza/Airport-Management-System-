package com.airport.parking.service;

import com.airport.common.exception.BusinessRuleException;
import com.airport.common.util.Periodes;
import com.airport.parking.entity.ConducteurTransport;
import com.airport.parking.entity.DemandeTransport;
import com.airport.parking.entity.VehiculeTransport;
import com.airport.parking.repository.CourseNavetteRepository;
import com.airport.parking.repository.DemandeTransportRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * "A vehicle or a driver is never assigned to two incompatible trips": a trip is incompatible
 * when its period overlaps another shuttle trip OR another accepted ride request of the same
 * vehicle / driver. Used by CourseNavetteService and DemandeTransportService.
 */
@Component
public class DisponibiliteTransport {

    private final CourseNavetteRepository courseRepository;
    private final DemandeTransportRepository demandeRepository;

    public DisponibiliteTransport(CourseNavetteRepository courseRepository,
                                  DemandeTransportRepository demandeRepository) {
        this.courseRepository = courseRepository;
        this.demandeRepository = demandeRepository;
    }

    /**
     * @param exclureCourseId the trip being edited (-1 if none)
     * @param exclureDemandeId the request being accepted (-1 if none)
     */
    public void verifier(VehiculeTransport vehicule, ConducteurTransport conducteur, LocalDateTime debut,
                         LocalDateTime fin, Long exclureCourseId, Long exclureDemandeId) {
        if (vehicule.getStatut() != VehiculeTransport.Statut.DISPONIBLE) {
            throw new BusinessRuleException("Le véhicule " + vehicule.getImmatriculation() + " n'est pas disponible.");
        }
        if (!Boolean.TRUE.equals(conducteur.getActif())) {
            throw new BusinessRuleException(conducteur.getPrenom() + " " + conducteur.getNom() + " n'est plus actif.");
        }
        if (!Objects.equals(vehicule.getPrestataire().getId(), conducteur.getPrestataire().getId())) {
            throw new BusinessRuleException("Le véhicule et le conducteur doivent appartenir au même prestataire.");
        }
        if (courseRepository.vehiculeOccupe(vehicule.getId(), debut, fin, exclureCourseId)
                || demandeAcceptee(demandeRepository.findByStatutAndVehiculeId(
                        DemandeTransport.Statut.ACCEPTEE, vehicule.getId()), debut, fin, exclureDemandeId)) {
            throw new BusinessRuleException("Le véhicule " + vehicule.getImmatriculation()
                    + " est déjà affecté à une autre course sur ce créneau.");
        }
        if (courseRepository.conducteurOccupe(conducteur.getId(), debut, fin, exclureCourseId)
                || demandeAcceptee(demandeRepository.findByStatutAndConducteurId(
                        DemandeTransport.Statut.ACCEPTEE, conducteur.getId()), debut, fin, exclureDemandeId)) {
            throw new BusinessRuleException(conducteur.getPrenom() + " " + conducteur.getNom()
                    + " conduit déjà une autre course sur ce créneau.");
        }
    }

    private static boolean demandeAcceptee(Iterable<DemandeTransport> demandes, LocalDateTime debut,
                                           LocalDateTime fin, Long exclureId) {
        for (DemandeTransport d : demandes) {
            if (!Objects.equals(d.getId(), exclureId)
                    && Periodes.chevauchent(d.getDateHeureSouhaitee(), d.finEstimee(), debut, fin)) {
                return true;
            }
        }
        return false;
    }
}
