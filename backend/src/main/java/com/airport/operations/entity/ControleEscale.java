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

import java.time.LocalDateTime;

/** A check done during a turnaround (security, fuel, technical, cabin). */
@Entity
@Table(name = "controle_escale")
@Getter
@Setter
@NoArgsConstructor
public class ControleEscale {

    public enum Type { SECURITE, CARBURANT, TECHNIQUE, CABINE }

    public enum Resultat { CONFORME, NON_CONFORME }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "escale_id", nullable = false)
    private EscaleAvion escale;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_controle", nullable = false, length = 20)
    private Type typeControle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Resultat resultat;

    @Column(length = 500)
    private String commentaire;

    @Column(name = "date_controle", nullable = false)
    private LocalDateTime dateControle;

    @Column(nullable = false, length = 100)
    private String controleur;
}
