package com.airport.rh.entity;

import com.airport.operations.entity.Terminal;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** An area of the airport with its security level (CRITIQUE = needs a security clearance). */
@Entity
@Table(name = "zone_aeroport")
@Getter
@Setter
@NoArgsConstructor
public class ZoneAeroport {

    public enum Niveau { PUBLIC, RESTREINT, CRITIQUE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 15)
    private String code;

    @Column(nullable = false, length = 100)
    private String nom;

    @Enumerated(EnumType.STRING)
    @Column(name = "niveau_surete", nullable = false, length = 20)
    private Niveau niveauSurete;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "terminal_id")
    private Terminal terminal;
}
