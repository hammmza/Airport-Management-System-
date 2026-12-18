package com.airport.maintenance.entity;

import com.airport.operations.entity.Terminal;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** An incident declared by an authorised staff member. */
@Entity
@Table(name = "incident")
@Getter
@Setter
@NoArgsConstructor
public class Incident {

    public enum Statut { DECLARE, EN_COURS, RESOLU, CLOS, ANNULE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String reference;

    @Column(nullable = false, length = 150)
    private String titre;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categorie_id", nullable = false)
    private CategorieIncident categorie;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Gravite gravite;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Statut statut = Statut.DECLARE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipement_id")
    private Equipement equipement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "terminal_id")
    private Terminal terminal;

    @Column(length = 150)
    private String localisation;

    @Column(name = "declare_par", nullable = false, length = 150)
    private String declarePar;

    @Column(name = "date_declaration", nullable = false)
    private LocalDateTime dateDeclaration;

    @Column(name = "date_resolution")
    private LocalDateTime dateResolution;

    @Column(name = "date_cloture")
    private LocalDateTime dateCloture;

    /** true while the incident is still to be handled (declared or in progress). */
    public boolean estOuvert() {
        return statut == Statut.DECLARE || statut == Statut.EN_COURS;
    }

    /** true if still open after the resolution time of its category. */
    public boolean estEnRetard(LocalDateTime maintenant) {
        return estOuvert() && dateDeclaration.plusHours(categorie.getDelaiResolutionHeures()).isBefore(maintenant);
    }
}
