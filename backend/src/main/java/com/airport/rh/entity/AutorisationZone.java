package com.airport.rh.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/** A badge allowed in a zone from dateDebut to dateFin (open-ended when empty). */
@Entity
@Table(name = "autorisation_zone")
@Getter
@Setter
@NoArgsConstructor
public class AutorisationZone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "badge_id", nullable = false)
    private BadgeAcces badge;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "zone_id", nullable = false)
    private ZoneAeroport zone;

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin")
    private LocalDate dateFin;

    public boolean estValideLe(LocalDate jour) {
        return !jour.isBefore(dateDebut) && (dateFin == null || !jour.isAfter(dateFin));
    }
}
