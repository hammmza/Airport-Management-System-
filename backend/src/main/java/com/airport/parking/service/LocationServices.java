package com.airport.parking.service;

import com.airport.common.crud.ChangementStatutRequest;
import com.airport.common.crud.CrudService;
import com.airport.common.exception.BusinessRuleException;
import com.airport.common.util.CodeGenerator;
import com.airport.common.util.Enums;
import com.airport.common.util.Periodes;
import com.airport.common.util.Textes;
import com.airport.parking.dto.LocationDto.ClientRequest;
import com.airport.parking.dto.LocationDto.ClientResponse;
import com.airport.parking.dto.LocationDto.ReservationRequest;
import com.airport.parking.dto.LocationDto.ReservationResponse;
import com.airport.parking.dto.LocationDto.VehiculeRequest;
import com.airport.parking.dto.LocationDto.VehiculeResponse;
import com.airport.parking.entity.ClientLocation;
import com.airport.parking.entity.ReservationLocation;
import com.airport.parking.entity.VehiculeLocation;
import com.airport.parking.repository.ClientLocationRepository;
import com.airport.parking.repository.ReservationLocationRepository;
import com.airport.parking.repository.VehiculeLocationRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** Car rental: customers, cars and rentals. */
public final class LocationServices {

    /** A driver must have held a licence for at least this long. */
    static final int ANNEES_PERMIS_MINIMUM = 2;

    private LocationServices() {
    }

    /** Price of a rental: every started day is charged (minimum one day). */
    static BigDecimal montant(BigDecimal tarifJour, LocalDateTime debut, LocalDateTime fin) {
        long minutes = Duration.between(debut, fin).toMinutes();
        long jours = Math.max(1, (minutes + 24 * 60 - 1) / (24 * 60));
        return tarifJour.multiply(BigDecimal.valueOf(jours)).setScale(3, RoundingMode.HALF_UP);
    }

    @Service
    public static class ClientLocationService extends CrudService<ClientLocation, ClientRequest, ClientResponse> {

        private final ClientLocationRepository repository;

        public ClientLocationService(ClientLocationRepository repository) {
            this.repository = repository;
        }

        @Override protected JpaRepository<ClientLocation, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Client"; }
        @Override protected ClientLocation newEntity() { return new ClientLocation(); }
        @Override protected Sort sort() { return Sort.by("nom", "prenom"); }

        @Override
        protected void apply(ClientRequest request, ClientLocation entity) {
            entity.setNom(request.nom().trim());
            entity.setPrenom(request.prenom().trim());
            entity.setEmail(request.email().trim().toLowerCase());
            entity.setTelephone(Textes.nettoyer(request.telephone()));
            entity.setNumeroPermis(Textes.majuscules(request.numeroPermis()));
            entity.setDatePermis(request.datePermis());
        }

        @Override
        protected ClientResponse toResponse(ClientLocation entity) {
            return ClientResponse.from(entity);
        }
    }

    @Service
    public static class VehiculeLocationService
            extends CrudService<VehiculeLocation, VehiculeRequest, VehiculeResponse> {

        private final VehiculeLocationRepository repository;

        public VehiculeLocationService(VehiculeLocationRepository repository) {
            this.repository = repository;
        }

        @Override protected JpaRepository<VehiculeLocation, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Véhicule de location"; }
        @Override protected VehiculeLocation newEntity() { return new VehiculeLocation(); }
        @Override protected Sort sort() { return Sort.by("marque", "modele"); }

        @Override
        protected void apply(VehiculeRequest request, VehiculeLocation entity) {
            entity.setImmatriculation(Textes.majuscules(request.immatriculation()));
            entity.setMarque(request.marque().trim());
            entity.setModele(request.modele().trim());
            entity.setCategorie(Enums.required(VehiculeLocation.Categorie.class, request.categorie(), "Catégorie"));
            entity.setTarifJour(request.tarifJour());
            entity.setKilometrage(request.kilometrage() != null ? request.kilometrage() : 0);
            VehiculeLocation.Statut statut = Enums.parse(VehiculeLocation.Statut.class, request.statut(), "Statut");
            entity.setStatut(statut != null ? statut : VehiculeLocation.Statut.DISPONIBLE);
        }

        @Override
        protected VehiculeResponse toResponse(VehiculeLocation entity) {
            return VehiculeResponse.from(entity);
        }
    }

    /**
     * Rentals. Rules: the car is available (not in maintenance or retired); the customer has held a
     * licence for 2 years at the start; NO OVERLAP with another (not cancelled) rental of the car;
     * the price is computed (started days x daily rate).
     * Status: CONFIRMEE -> EN_COURS -> TERMINEE, or ANNULEE from CONFIRMEE.
     */
    @Service
    public static class ReservationLocationService
            extends CrudService<ReservationLocation, ReservationRequest, ReservationResponse> {

        private final ReservationLocationRepository repository;
        private final ClientLocationRepository clientRepository;
        private final VehiculeLocationRepository vehiculeRepository;

        public ReservationLocationService(ReservationLocationRepository repository,
                                          ClientLocationRepository clientRepository,
                                          VehiculeLocationRepository vehiculeRepository) {
            this.repository = repository;
            this.clientRepository = clientRepository;
            this.vehiculeRepository = vehiculeRepository;
        }

        @Override protected JpaRepository<ReservationLocation, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Location"; }
        @Override protected ReservationLocation newEntity() { return new ReservationLocation(); }
        @Override protected Sort sort() { return Sort.by(Sort.Direction.DESC, "debut"); }

        @Override
        protected List<ReservationLocation> search(Map<String, String> filters) {
            String statut = filter(filters, "statut");
            return repository.findAll(sort()).stream()
                    .filter(r -> statut == null || r.getStatut().name().equals(statut))
                    .toList();
        }

        @Override
        protected void apply(ReservationRequest request, ReservationLocation location) {
            if (location.getId() != null && location.getStatut() != ReservationLocation.Statut.CONFIRMEE) {
                throw new BusinessRuleException("Seule une location confirmée (non commencée) peut être modifiée.");
            }
            Periodes.verifierOrdre(request.debut(), request.fin(), "Location");
            ClientLocation client = trouver(clientRepository, request.clientId(), "Client");
            VehiculeLocation vehicule = trouver(vehiculeRepository, request.vehiculeId(), "Véhicule de location");
            if (vehicule.getStatut() != VehiculeLocation.Statut.DISPONIBLE) {
                throw new BusinessRuleException("Le véhicule " + vehicule.getImmatriculation() + " n'est pas disponible.");
            }
            if (client.getDatePermis().plusYears(ANNEES_PERMIS_MINIMUM).isAfter(request.debut().toLocalDate())) {
                throw new BusinessRuleException("Le client doit avoir le permis depuis au moins "
                        + ANNEES_PERMIS_MINIMUM + " ans.");
            }
            if (repository.vehiculeReserve(vehicule.getId(), request.debut(), request.fin(),
                    exclure(location.getId()))) {
                throw new BusinessRuleException("Le véhicule " + vehicule.getImmatriculation()
                        + " est déjà loué sur cette période.");
            }
            location.setClient(client);
            location.setVehicule(vehicule);
            location.setDebut(request.debut());
            location.setFin(request.fin());
            location.setMontant(montant(vehicule.getTarifJour(), request.debut(), request.fin()));
            if (location.getReference() == null) {
                String reference;
                do {
                    reference = "L" + CodeGenerator.alphanumeric(7);
                } while (repository.existsByReference(reference));
                location.setReference(reference);
            }
        }

        /** POST /api/location/reservations/{id}/statut */
        @Transactional
        public ReservationResponse changerStatut(Long id, ChangementStatutRequest request) {
            ReservationLocation location = findEntity(id);
            ReservationLocation.Statut nouveau =
                    Enums.required(ReservationLocation.Statut.class, request.statut(), "Statut");
            boolean permis = switch (location.getStatut()) {
                case CONFIRMEE -> nouveau == ReservationLocation.Statut.EN_COURS
                        || nouveau == ReservationLocation.Statut.ANNULEE;
                case EN_COURS -> nouveau == ReservationLocation.Statut.TERMINEE;
                case TERMINEE, ANNULEE -> false;
            };
            if (!permis) {
                throw new BusinessRuleException("Changement impossible : " + location.getStatut() + " → " + nouveau + ".");
            }
            location.setStatut(nouveau);
            return toResponse(location);
        }

        @Override
        protected ReservationResponse toResponse(ReservationLocation entity) {
            return ReservationResponse.from(entity);
        }
    }
}
