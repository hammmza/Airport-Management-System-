package com.airport.rh.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** One badge read at a zone door, authorised or refused (with the reason). */
@Entity
@Table(name = "journal_acces_zone")
@Getter
@Setter
@NoArgsConstructor
public class JournalAccesZone {

    public enum Sens { ENTREE, SORTIE }

    public enum Resultat { AUTORISE, REFUSE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "badge_id")
    private BadgeAcces badge;

    @Column(name = "numero_badge", nullable = false, length = 20)
    private String numeroBadge;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "zone_id", nullable = false)
    private ZoneAeroport zone;

    @Column(name = "date_heure", nullable = false)
    private LocalDateTime dateHeure;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Sens sens;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Resultat resultat;

    @Column(name = "motif_refus", length = 200)
    private String motifRefus;
}
