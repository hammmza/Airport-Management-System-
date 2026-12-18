package com.airport.rh.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** The decision on a leave request (one per request); a refusal is justified. */
@Entity
@Table(name = "decision_conge")
@Getter
@Setter
@NoArgsConstructor
public class DecisionConge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "demande_id", nullable = false, unique = true)
    private DemandeConge demande;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DemandeConge.Statut decision;

    @Column(length = 300)
    private String commentaire;

    @Column(nullable = false, length = 150)
    private String decideur;

    @Column(name = "date_decision", nullable = false)
    private LocalDateTime dateDecision;
}
