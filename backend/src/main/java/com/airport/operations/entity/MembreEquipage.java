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

/** A pilot or cabin crew member of an airline. */
@Entity
@Table(name = "membre_equipage")
@Getter
@Setter
@NoArgsConstructor
public class MembreEquipage {

    public enum Fonction { COMMANDANT, COPILOTE, CHEF_CABINE, PNC }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String matricule;

    @Column(nullable = false, length = 80)
    private String nom;

    @Column(nullable = false, length = 80)
    private String prenom;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Fonction fonction;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "compagnie_id", nullable = false)
    private CompagnieAerienne compagnie;

    @Column(name = "numero_licence", length = 30)
    private String numeroLicence;

    @Column(nullable = false)
    private Boolean actif = true;
}
