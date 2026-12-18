package com.airport.parking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Seats booked on a shuttle trip. A trip never carries more passengers than its vehicle holds. */
@Entity
@Table(name = "reservation_navette")
@Getter
@Setter
@NoArgsConstructor
public class ReservationNavette {

    public enum Statut { CONFIRMEE, ANNULEE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private CourseNavette course;

    @Column(name = "passager_nom", nullable = false, length = 120)
    private String passagerNom;

    @Column(name = "passager_email", length = 150)
    private String passagerEmail;

    @Column(name = "nombre_places", nullable = false)
    private Integer nombrePlaces;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "arret_montee_id", nullable = false)
    private ArretTransport arretMontee;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "arret_descente_id", nullable = false)
    private ArretTransport arretDescente;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Statut statut = Statut.CONFIRMEE;
}
