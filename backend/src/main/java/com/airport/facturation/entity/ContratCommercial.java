package com.airport.facturation.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/** A commercial contract with a customer (concession, service, lease...). */
@Entity
@Table(name = "contrat_commercial")
@Getter
@Setter
@NoArgsConstructor
public class ContratCommercial {

    public enum Statut { BROUILLON, ACTIF, RESILIE, EXPIRE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String reference;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private ClientFacturation client;

    @Column(nullable = false, length = 200)
    private String objet;

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin")
    private LocalDate dateFin;

    @Column(name = "montant_mensuel", precision = 12, scale = 3)
    private BigDecimal montantMensuel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Statut statut = Statut.BROUILLON;

    @Column(length = 1000)
    private String conditions;
}
