package com.airport.communication.dto;

import com.airport.communication.entity.AnnonceAeroport;
import com.airport.communication.entity.DestinataireNotification;
import com.airport.communication.entity.NotificationAms;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/** Airport announcements and internal notifications. */
public final class CommunicationDto {

    private CommunicationDto() {
    }

    public record AnnonceRequest(@NotBlank @Size(max = 120) String titre, @NotBlank @Size(max = 1000) String message,
                                 @NotBlank String typeAnnonce, String priorite, Long volId,
                                 @NotNull LocalDateTime debutDiffusion, @NotNull LocalDateTime finDiffusion,
                                 Boolean active) {
    }

    public record AnnonceResponse(Long id, String titre, String message, String typeAnnonce, String priorite,
                                  Long volId, String volNumero, LocalDateTime debutDiffusion,
                                  LocalDateTime finDiffusion, Boolean active, boolean enDiffusion, String auteur) {
        public static AnnonceResponse from(AnnonceAeroport a, LocalDateTime maintenant) {
            return new AnnonceResponse(a.getId(), a.getTitre(), a.getMessage(), a.getTypeAnnonce().name(),
                    a.getPriorite().name(), a.getVol() != null ? a.getVol().getId() : null,
                    a.getVol() != null ? a.getVol().getNumeroVol() : null, a.getDebutDiffusion(),
                    a.getFinDiffusion(), a.getActive(), a.estDiffuseeLe(maintenant), a.getAuteur());
        }
    }

    public record NotificationRequest(@NotBlank @Size(max = 120) String titre,
                                      @NotBlank @Size(max = 1000) String message, @NotBlank String categorie,
                                      String priorite, @Size(max = 50) String roleCible) {
    }

    public record NotificationResponse(Long id, String titre, String message, String categorie, String priorite,
                                       String roleCible, LocalDateTime dateCreation, String auteur,
                                       long destinataires, long lues) {
        public static NotificationResponse from(NotificationAms n, long destinataires, long lues) {
            return new NotificationResponse(n.getId(), n.getTitre(), n.getMessage(), n.getCategorie().name(),
                    n.getPriorite().name(), n.getRoleCible(), n.getDateCreation(), n.getAuteur(), destinataires, lues);
        }
    }

    /** A notification as its recipient sees it ("Mes notifications"). */
    public record MaNotificationResponse(Long id, String titre, String message, String categorie, String priorite,
                                         LocalDateTime dateCreation, String auteur, Boolean lue,
                                         LocalDateTime dateLecture) {
        public static MaNotificationResponse from(DestinataireNotification d) {
            NotificationAms n = d.getNotification();
            return new MaNotificationResponse(d.getId(), n.getTitre(), n.getMessage(), n.getCategorie().name(),
                    n.getPriorite().name(), n.getDateCreation(), n.getAuteur(), d.getLue(), d.getDateLecture());
        }
    }
}
