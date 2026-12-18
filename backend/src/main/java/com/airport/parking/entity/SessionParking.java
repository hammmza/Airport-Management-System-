package com.airport.parking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** A stay in a car park: from the entry (ticket printed) to the exit (fee computed). */
@Entity
@Table(name = "session_parking")
@Getter
@Setter
@NoArgsConstructor
public class SessionParking {

    public enum Statut { EN_COURS, TERMINEE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String ticket;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parking_id", nullable = false)
    private ParkingVoiture parking;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_id")
    private PlaceParking place;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id")
    private ReservationParking reservation;

    @Column(nullable = false, length = 15)
    private String immatriculation;

    @Column(nullable = false)
    private LocalDateTime entree;

    private LocalDateTime sortie;

    @Column(precision = 10, scale = 3)
    private BigDecimal montant;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Statut statut = Statut.EN_COURS;
}
