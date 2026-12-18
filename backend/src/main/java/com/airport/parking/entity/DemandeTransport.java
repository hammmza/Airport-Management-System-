package com.airport.parking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** A request for a taxi, ride or adapted transport, accepted with a vehicle and a driver. */
@Entity
@Table(name = "demande_transport")
@Getter
@Setter
@NoArgsConstructor
public class DemandeTransport {

    public enum Type { TAXI, VTC, NAVETTE, PMR }

    public enum Statut { NOUVELLE, ACCEPTEE, REFUSEE, TERMINEE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "demandeur_nom", nullable = false, length = 120)
    private String demandeurNom;

    @Column(name = "demandeur_telephone", nullable = false, length = 20)
    private String demandeurTelephone;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_transport", nullable = false, length = 20)
    private Type typeTransport;

    @Column(name = "adresse_prise_en_charge", nullable = false, length = 200)
    private String adressePriseEnCharge;

    @Column(nullable = false, length = 200)
    private String destination;

    @Column(name = "date_heure_souhaitee", nullable = false)
    private LocalDateTime dateHeureSouhaitee;

    @Column(name = "duree_estimee_minutes", nullable = false)
    private Integer dureeEstimeeMinutes = 60;

    @Column(name = "nombre_passagers", nullable = false)
    private Integer nombrePassagers = 1;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicule_id")
    private VehiculeTransport vehicule;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conducteur_id")
    private ConducteurTransport conducteur;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Statut statut = Statut.NOUVELLE;

    @Column(length = 300)
    private String commentaire;

    /** End of the ride: wished time + estimated duration. */
    public LocalDateTime finEstimee() {
        return dateHeureSouhaitee.plusMinutes(dureeEstimeeMinutes);
    }
}
