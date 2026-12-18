package com.airport.operations.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A boarding gate (A1, B4...). Two flights cannot use it during overlapping slots. */
@Entity
@Table(name = "porte_embarquement")
@Getter
@Setter
@NoArgsConstructor
public class PorteEmbarquement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String code;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "terminal_id", nullable = false)
    private Terminal terminal;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_porte", nullable = false, length = 20)
    private TypeAcces typePorte = TypeAcces.CONTACT;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutRessource statut = StatutRessource.DISPONIBLE;
}
