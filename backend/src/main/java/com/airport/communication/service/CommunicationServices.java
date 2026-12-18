package com.airport.communication.service;

import com.airport.auth.entity.Utilisateur;
import com.airport.auth.repository.UtilisateurRepository;
import com.airport.common.crud.CrudService;
import com.airport.common.exception.BusinessRuleException;
import com.airport.common.exception.ResourceNotFoundException;
import com.airport.common.exception.UnauthorizedException;
import com.airport.common.util.CurrentUser;
import com.airport.common.util.Enums;
import com.airport.common.util.Textes;
import com.airport.communication.dto.CommunicationDto.AnnonceRequest;
import com.airport.communication.dto.CommunicationDto.AnnonceResponse;
import com.airport.communication.dto.CommunicationDto.MaNotificationResponse;
import com.airport.communication.dto.CommunicationDto.NotificationRequest;
import com.airport.communication.dto.CommunicationDto.NotificationResponse;
import com.airport.communication.entity.AnnonceAeroport;
import com.airport.communication.entity.DestinataireNotification;
import com.airport.communication.entity.NotificationAms;
import com.airport.communication.repository.AnnonceAeroportRepository;
import com.airport.communication.repository.DestinataireNotificationRepository;
import com.airport.communication.repository.NotificationAmsRepository;
import com.airport.operations.repository.VolRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** Airport announcements and internal notifications. */
public final class CommunicationServices {

    private CommunicationServices() {
    }

    /**
     * Public announcements. The end of broadcasting is after its start; the active list
     * (GET /api/communication/annonces/actives, public) shows the announcements broadcast now,
     * the most important first.
     */
    @Service
    public static class AnnonceService extends CrudService<AnnonceAeroport, AnnonceRequest, AnnonceResponse> {
        private final AnnonceAeroportRepository repository;
        private final VolRepository volRepository;
        private final Clock clock;

        public AnnonceService(AnnonceAeroportRepository repository, VolRepository volRepository, Clock clock) {
            this.repository = repository;
            this.volRepository = volRepository;
            this.clock = clock;
        }

        @Override protected JpaRepository<AnnonceAeroport, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Annonce"; }
        @Override protected AnnonceAeroport newEntity() { return new AnnonceAeroport(); }
        @Override protected Sort sort() { return Sort.by(Sort.Direction.DESC, "debutDiffusion"); }

        @Override
        protected void apply(AnnonceRequest request, AnnonceAeroport annonce) {
            if (!request.finDiffusion().isAfter(request.debutDiffusion())) {
                throw new BusinessRuleException("La fin de diffusion doit être après le début.");
            }
            annonce.setTitre(request.titre().trim());
            annonce.setMessage(request.message().trim());
            annonce.setTypeAnnonce(Enums.required(AnnonceAeroport.Type.class, request.typeAnnonce(), "Type"));
            AnnonceAeroport.Priorite priorite = Enums.parse(AnnonceAeroport.Priorite.class, request.priorite(), "Priorité");
            annonce.setPriorite(priorite != null ? priorite : AnnonceAeroport.Priorite.NORMALE);
            annonce.setVol(trouver(volRepository, request.volId(), "Vol"));
            annonce.setDebutDiffusion(request.debutDiffusion());
            annonce.setFinDiffusion(request.finDiffusion());
            annonce.setActive(request.active() == null || request.active());
            if (annonce.getAuteur() == null) {
                annonce.setAuteur(CurrentUser.email());
            }
        }

        /** Announcements broadcast now: CRITIQUE first, then HAUTE, then NORMALE; newest first. */
        public List<AnnonceResponse> actives() {
            LocalDateTime maintenant = LocalDateTime.now(clock);
            return repository.findAll().stream()
                    .filter(a -> a.estDiffuseeLe(maintenant))
                    .sorted(Comparator.comparing((AnnonceAeroport a) -> a.getPriorite().ordinal()).reversed()
                            .thenComparing(AnnonceAeroport::getDebutDiffusion, Comparator.reverseOrder()))
                    .map(a -> AnnonceResponse.from(a, maintenant))
                    .toList();
        }

        @Override
        protected AnnonceResponse toResponse(AnnonceAeroport entity) {
            return AnnonceResponse.from(entity, LocalDateTime.now(clock));
        }
    }

    /**
     * Internal notifications. Sending one creates a row for every active user having the target role
     * (every active user when no role). A sent notification is not modified (only deleted).
     * Other modules call notifier(...) to alert a team automatically.
     */
    @Service
    public static class NotificationService
            extends CrudService<NotificationAms, NotificationRequest, NotificationResponse> {
        private final NotificationAmsRepository repository;
        private final DestinataireNotificationRepository destinataireRepository;
        private final UtilisateurRepository utilisateurRepository;
        private final Clock clock;

        public NotificationService(NotificationAmsRepository repository,
                                   DestinataireNotificationRepository destinataireRepository,
                                   UtilisateurRepository utilisateurRepository, Clock clock) {
            this.repository = repository;
            this.destinataireRepository = destinataireRepository;
            this.utilisateurRepository = utilisateurRepository;
            this.clock = clock;
        }

        @Override protected JpaRepository<NotificationAms, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Notification"; }
        @Override protected NotificationAms newEntity() { return new NotificationAms(); }
        @Override protected Sort sort() { return Sort.by(Sort.Direction.DESC, "dateCreation"); }

        @Override
        protected List<NotificationAms> search(Map<String, String> filters) {
            String categorie = filter(filters, "categorie");
            return repository.findAll(sort()).stream()
                    .filter(n -> categorie == null || n.getCategorie().name().equals(categorie))
                    .toList();
        }

        @Override
        protected void apply(NotificationRequest request, NotificationAms notification) {
            if (notification.getId() != null) {
                throw new BusinessRuleException("Une notification envoyée ne se modifie pas.");
            }
            notification.setTitre(request.titre().trim());
            notification.setMessage(request.message().trim());
            notification.setCategorie(Enums.required(NotificationAms.Categorie.class, request.categorie(), "Catégorie"));
            var priorite = Enums.parse(com.airport.communication.entity.AnnonceAeroport.Priorite.class,
                    request.priorite(), "Priorité");
            notification.setPriorite(priorite != null ? priorite
                    : com.airport.communication.entity.AnnonceAeroport.Priorite.NORMALE);
            notification.setRoleCible(Textes.majuscules(request.roleCible()));
            notification.setDateCreation(LocalDateTime.now(clock));
            notification.setAuteur(CurrentUser.email());
        }

        @Override
        @Transactional
        public NotificationResponse create(NotificationRequest request) {
            NotificationResponse creee = super.create(request);
            NotificationAms notification = findEntity(creee.id());
            List<Utilisateur> destinataires = notification.getRoleCible() == null
                    ? utilisateurRepository.findByActifTrue()
                    : utilisateurRepository.findActifsAvecRole(notification.getRoleCible());
            if (destinataires.isEmpty()) {
                throw new BusinessRuleException("Aucun utilisateur actif n'a le rôle " + notification.getRoleCible() + ".");
            }
            for (Utilisateur utilisateur : destinataires) {
                DestinataireNotification destinataire = new DestinataireNotification();
                destinataire.setNotification(notification);
                destinataire.setUtilisateur(utilisateur);
                destinataireRepository.save(destinataire);
            }
            return toResponse(notification);
        }

        /** Used by the other modules: sends a notification to a role, without failing if nobody has it. */
        @Transactional
        public void notifier(String titre, String message, NotificationAms.Categorie categorie, String roleCible) {
            // Nobody to notify: nothing is created, and the business action that called us still succeeds.
            if (roleCible != null && utilisateurRepository.findActifsAvecRole(roleCible).isEmpty()) {
                return;
            }
            create(new NotificationRequest(titre, message, categorie.name(), "HAUTE", roleCible));
        }

        // ---------- "Mes notifications" (any logged-in user) ----------

        public List<MaNotificationResponse> mesNotifications() {
            return destinataireRepository.findByUtilisateurIdOrderByNotificationDateCreationDesc(utilisateurConnecte())
                    .stream().map(MaNotificationResponse::from).toList();
        }

        public long nombreNonLues() {
            return destinataireRepository.countByUtilisateurIdAndLueFalse(utilisateurConnecte());
        }

        /** Marks one of MY notifications as read (another user's notification answers 404). */
        @Transactional
        public MaNotificationResponse marquerLue(Long destinataireId) {
            DestinataireNotification destinataire = destinataireRepository
                    .findByIdAndUtilisateurId(destinataireId, utilisateurConnecte())
                    .orElseThrow(() -> new ResourceNotFoundException("Notification", destinataireId));
            if (!Boolean.TRUE.equals(destinataire.getLue())) {
                destinataire.setLue(true);
                destinataire.setDateLecture(LocalDateTime.now(clock));
            }
            return MaNotificationResponse.from(destinataire);
        }

        private static Long utilisateurConnecte() {
            Long id = CurrentUser.id();
            if (id == null) {
                throw new UnauthorizedException("Connexion requise.");
            }
            return id;
        }

        @Override
        protected NotificationResponse toResponse(NotificationAms entity) {
            long total = entity.getId() == null ? 0 : destinataireRepository.countByNotificationId(entity.getId());
            long lues = entity.getId() == null ? 0 : destinataireRepository.countByNotificationIdAndLueTrue(entity.getId());
            return NotificationResponse.from(entity, total, lues);
        }
    }
}
