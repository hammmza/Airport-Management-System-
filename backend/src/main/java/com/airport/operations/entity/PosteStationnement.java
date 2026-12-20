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

/** An aircraft parking stand. One aircraft at a time: assignments must not overlap. */
@Entity
@Table(name = "poste_stationnement_avion")
@Getter
@Setter
@NoArgsConstructor
public class PosteStationnement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String code;

    /** The terminal of a contact stand; empty for a remote stand. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "terminal_id")
    private Terminal terminal;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_poste", nullable = false, length = 20)
    private TypeAcces typePoste = TypeAcces.CONTACT;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutRessource statut = StatutRessource.DISPONIBLE;
}
