package com.airport.stocks.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A supplier. Its delivery delay gives the expected delivery date of an order. */
@Entity
@Table(name = "fournisseur")
@Getter
@Setter
@NoArgsConstructor
public class Fournisseur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 15)
    private String code;

    @Column(name = "raison_sociale", nullable = false, length = 150)
    private String raisonSociale;

    @Column(length = 150)
    private String email;

    @Column(length = 20)
    private String telephone;

    @Column(length = 250)
    private String adresse;

    @Column(name = "delai_livraison_jours", nullable = false)
    private Integer delaiLivraisonJours = 7;

    @Column(nullable = false)
    private Boolean actif = true;
}
