package com.airport.communication.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * An internal message of the Airport Management System. It is delivered to every active user
 * having roleCible (or to everyone when empty): one destinataire_notification row per user.
 */
@Entity
@Table(name = "notification_ams")
@Getter
@Setter
@NoArgsConstructor
public class NotificationAms {

    public enum Categorie { VOL, FRET, STOCK, MAINTENANCE, RH, FACTURATION, SYSTEME }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String titre;

    @Column(nullable = false, length = 1000)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Categorie categorie;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AnnonceAeroport.Priorite priorite = AnnonceAeroport.Priorite.NORMALE;

    @Column(name = "role_cible", length = 50)
    private String roleCible;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;

    @Column(length = 150)
    private String auteur;
}
