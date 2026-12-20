package com.airport.parking.service;

import com.airport.common.crud.CrudService;
import com.airport.common.util.Enums;
import com.airport.common.util.Textes;
import com.airport.parking.dto.TransportDto.ArretRequest;
import com.airport.parking.dto.TransportDto.ArretResponse;
import com.airport.parking.dto.TransportDto.ConducteurRequest;
import com.airport.parking.dto.TransportDto.ConducteurResponse;
import com.airport.parking.dto.TransportDto.LigneRequest;
import com.airport.parking.dto.TransportDto.LigneResponse;
import com.airport.parking.dto.TransportDto.PrestataireRequest;
import com.airport.parking.dto.TransportDto.PrestataireResponse;
import com.airport.parking.dto.TransportDto.VehiculeRequest;
import com.airport.parking.dto.TransportDto.VehiculeResponse;
import com.airport.parking.entity.ArretTransport;
import com.airport.parking.entity.ConducteurTransport;
import com.airport.parking.entity.LigneNavette;
import com.airport.parking.entity.PrestataireTransport;
import com.airport.parking.entity.VehiculeTransport;
import com.airport.parking.repository.ArretTransportRepository;
import com.airport.parking.repository.ConducteurTransportRepository;
import com.airport.parking.repository.LigneNavetteRepository;
import com.airport.parking.repository.PrestataireTransportRepository;
import com.airport.parking.repository.VehiculeTransportRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

/**
 * Reference data of ground transport (companies, vehicles, drivers, stops, lines).
 * Simple lists: one small service per table, grouped in this file as nested classes
 * because they only copy fields (the business rules are in the trip and request services).
 */
public final class TransportReferentielServices {

    private TransportReferentielServices() {
    }

    @Service
    public static class PrestataireService
            extends CrudService<PrestataireTransport, PrestataireRequest, PrestataireResponse> {

        private final PrestataireTransportRepository repository;

        public PrestataireService(PrestataireTransportRepository repository) {
            this.repository = repository;
        }

        @Override protected JpaRepository<PrestataireTransport, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Prestataire"; }
        @Override protected PrestataireTransport newEntity() { return new PrestataireTransport(); }
        @Override protected Sort sort() { return Sort.by("nom"); }

        @Override
        protected void apply(PrestataireRequest request, PrestataireTransport entity) {
            entity.setNom(request.nom().trim());
            entity.setTypePrestation(Enums.required(PrestataireTransport.Type.class, request.typePrestation(),
                    "Type de prestation"));
            entity.setTelephone(Textes.nettoyer(request.telephone()));
            entity.setEmail(Textes.nettoyer(request.email()));
            entity.setActif(request.actif() == null || request.actif());
        }

        @Override
        protected PrestataireResponse toResponse(PrestataireTransport entity) {
            return PrestataireResponse.from(entity);
        }
    }

    @Service
    public static class VehiculeTransportService
            extends CrudService<VehiculeTransport, VehiculeRequest, VehiculeResponse> {

        private final VehiculeTransportRepository repository;
        private final PrestataireTransportRepository prestataireRepository;

        public VehiculeTransportService(VehiculeTransportRepository repository,
                                        PrestataireTransportRepository prestataireRepository) {
            this.repository = repository;
            this.prestataireRepository = prestataireRepository;
        }

        @Override protected JpaRepository<VehiculeTransport, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Véhicule"; }
        @Override protected VehiculeTransport newEntity() { return new VehiculeTransport(); }
        @Override protected Sort sort() { return Sort.by("immatriculation"); }

        @Override
        protected void apply(VehiculeRequest request, VehiculeTransport entity) {
            entity.setImmatriculation(Textes.majuscules(request.immatriculation()));
            entity.setPrestataire(trouver(prestataireRepository, request.prestataireId(), "Prestataire"));
            entity.setTypeVehicule(Enums.required(VehiculeTransport.Type.class, request.typeVehicule(),
                    "Type de véhicule"));
            entity.setCapacite(request.capacite());
            VehiculeTransport.Statut statut = Enums.parse(VehiculeTransport.Statut.class, request.statut(), "Statut");
            entity.setStatut(statut != null ? statut : VehiculeTransport.Statut.DISPONIBLE);
        }

        @Override
        protected VehiculeResponse toResponse(VehiculeTransport entity) {
            return VehiculeResponse.from(entity);
        }
    }

    @Service
    public static class ConducteurService
            extends CrudService<ConducteurTransport, ConducteurRequest, ConducteurResponse> {

        private final ConducteurTransportRepository repository;
        private final PrestataireTransportRepository prestataireRepository;

        public ConducteurService(ConducteurTransportRepository repository,
                                 PrestataireTransportRepository prestataireRepository) {
            this.repository = repository;
            this.prestataireRepository = prestataireRepository;
        }

        @Override protected JpaRepository<ConducteurTransport, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Conducteur"; }
        @Override protected ConducteurTransport newEntity() { return new ConducteurTransport(); }
        @Override protected Sort sort() { return Sort.by("nom", "prenom"); }

        @Override
        protected void apply(ConducteurRequest request, ConducteurTransport entity) {
            entity.setPrestataire(trouver(prestataireRepository, request.prestataireId(), "Prestataire"));
            entity.setNom(request.nom().trim());
            entity.setPrenom(request.prenom().trim());
            entity.setNumeroPermis(Textes.majuscules(request.numeroPermis()));
            entity.setTelephone(Textes.nettoyer(request.telephone()));
            entity.setActif(request.actif() == null || request.actif());
        }

        @Override
        protected ConducteurResponse toResponse(ConducteurTransport entity) {
            return ConducteurResponse.from(entity);
        }
    }

    @Service
    public static class ArretService extends CrudService<ArretTransport, ArretRequest, ArretResponse> {

        private final ArretTransportRepository repository;

        public ArretService(ArretTransportRepository repository) {
            this.repository = repository;
        }

        @Override protected JpaRepository<ArretTransport, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Arrêt"; }
        @Override protected ArretTransport newEntity() { return new ArretTransport(); }
        @Override protected Sort sort() { return Sort.by("nom"); }

        @Override
        protected void apply(ArretRequest request, ArretTransport entity) {
            entity.setCode(Textes.majuscules(request.code()));
            entity.setNom(request.nom().trim());
            entity.setTypeArret(Enums.required(ArretTransport.Type.class, request.typeArret(), "Type d'arrêt"));
            entity.setAdresse(Textes.nettoyer(request.adresse()));
        }

        @Override
        protected ArretResponse toResponse(ArretTransport entity) {
            return ArretResponse.from(entity);
        }
    }

    @Service
    public static class LigneService extends CrudService<LigneNavette, LigneRequest, LigneResponse> {

        private final LigneNavetteRepository repository;

        public LigneService(LigneNavetteRepository repository) {
            this.repository = repository;
        }

        @Override protected JpaRepository<LigneNavette, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Ligne de navette"; }
        @Override protected LigneNavette newEntity() { return new LigneNavette(); }
        @Override protected Sort sort() { return Sort.by("code"); }

        @Override
        protected void apply(LigneRequest request, LigneNavette entity) {
            entity.setCode(Textes.majuscules(request.code()));
            entity.setNom(request.nom().trim());
            entity.setFrequenceMinutes(request.frequenceMinutes());
            entity.setActif(request.actif() == null || request.actif());
        }

        @Override
        protected LigneResponse toResponse(LigneNavette entity) {
            return LigneResponse.from(entity);
        }
    }
}
