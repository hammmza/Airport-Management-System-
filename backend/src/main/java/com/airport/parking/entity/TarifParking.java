package com.airport.parking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Rate of a car park, valid from dateDebut to dateFin (open-ended when empty):
 * the first franchiseMinutes are free, then each started hour costs prixHeure,
 * and one day never costs more than plafondJour.
 */
@Entity
@Table(name = "tarif_parking")
@Getter
@Setter
@NoArgsConstructor
public class TarifParking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parking_id", nullable = false)
    private ParkingVoiture parking;

    @Column(nullable = false, length = 100)
    private String libelle;

    @Column(name = "franchise_minutes", nullable = false)
    private Integer franchiseMinutes = 0;

    @Column(name = "prix_heure", nullable = false, precision = 10, scale = 3)
    private BigDecimal prixHeure;

    @Column(name = "plafond_jour", nullable = false, precision = 10, scale = 3)
    private BigDecimal plafondJour;

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin")
    private LocalDate dateFin;

    public boolean estValideLe(LocalDate jour) {
        return !jour.isBefore(dateDebut) && (dateFin == null || !jour.isAfter(dateFin));
    }
}
