package com.airport.communication.entity;

import com.airport.auth.entity.Utilisateur;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** A notification delivered to one user, read or not. */
@Entity
@Table(name = "destinataire_notification")
@Getter
@Setter
@NoArgsConstructor
public class DestinataireNotification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "notification_id", nullable = false)
    private NotificationAms notification;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    @Column(nullable = false)
    private Boolean lue = false;

    @Column(name = "date_lecture")
    private LocalDateTime dateLecture;
}
