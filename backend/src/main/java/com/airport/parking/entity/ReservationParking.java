package com.airport.parking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** A space booked in advance for a period. Two active bookings of a space never overlap. */
@Entity
@Table(name = "reservation_parking")
@Getter
@Setter
@NoArgsConstructor
public class ReservationParking {

    public enum Statut { CONFIRMEE, ANNULEE, TERMINEE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 8)
    private String reference;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "place_id", nullable = false)
    private PlaceParking place;

    @Column(name = "client_nom", nullable = false, length = 120)
    private String clientNom;

    @Column(name = "client_email", nullable = false, length = 150)
    private String clientEmail;

    @Column(nullable = false, length = 15)
    private String immatriculation;

    @Column(nullable = false)
    private LocalDateTime debut;

    @Column(nullable = false)
    private LocalDateTime fin;

    @Column(name = "montant_estime", nullable = false, precision = 10, scale = 3)
    private BigDecimal montantEstime = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Statut statut = Statut.CONFIRMEE;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;
}
