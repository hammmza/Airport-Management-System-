package com.airport.admin.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Audit line: who called which write endpoint of the API, when, with which result. */
@Entity
@Table(name = "journal_action")
@Getter
@Setter
@NoArgsConstructor
public class JournalAction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "utilisateur_email", nullable = false, length = 150)
    private String utilisateurEmail;

    @Column(nullable = false, length = 10)
    private String methode;

    @Column(nullable = false, length = 250)
    private String chemin;

    @Column(name = "statut_http", nullable = false)
    private Integer statutHttp;

    @Column(name = "date_heure", nullable = false)
    private LocalDateTime dateHeure;

    @Column(name = "adresse_ip", length = 45)
    private String adresseIp;
}
