package com.airport.rh.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** A leave request; nombreJours = working days (Monday to Friday) of the period. */
@Entity
@Table(name = "demande_conge")
@Getter
@Setter
@NoArgsConstructor
public class DemandeConge {

    public enum Type { ANNUEL, MALADIE, SANS_SOLDE, EXCEPTIONNEL }

    public enum Statut { EN_ATTENTE, APPROUVEE, REFUSEE, ANNULEE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employe_id", nullable = false)
    private Employe employe;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_conge", nullable = false, length = 20)
    private Type typeConge;

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin;

    @Column(name = "nombre_jours", nullable = false, precision = 5, scale = 1)
    private BigDecimal nombreJours;

    @Column(length = 300)
    private String motif;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Statut statut = Statut.EN_ATTENTE;

    @Column(name = "date_demande", nullable = false)
    private LocalDateTime dateDemande;

    public boolean couvre(LocalDate jour) {
        return !jour.isBefore(dateDebut) && !jour.isAfter(dateFin);
    }
}
