package com.airport.maintenance.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A category of incidents with its default severity and its resolution time. */
@Entity
@Table(name = "categorie_incident")
@Getter
@Setter
@NoArgsConstructor
public class CategorieIncident {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Column(nullable = false, length = 100)
    private String libelle;

    @Enumerated(EnumType.STRING)
    @Column(name = "gravite_defaut", nullable = false, length = 10)
    private Gravite graviteDefaut;

    @Column(name = "delai_resolution_heures", nullable = false)
    private Integer delaiResolutionHeures;
}
