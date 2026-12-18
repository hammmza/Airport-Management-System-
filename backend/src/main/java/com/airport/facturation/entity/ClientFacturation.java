package com.airport.facturation.entity;

import com.airport.operations.entity.CompagnieAerienne;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A customer that receives invoices (airline, tenant, service provider...). */
@Entity
@Table(name = "client_facturation")
@Getter
@Setter
@NoArgsConstructor
public class ClientFacturation {

    public enum Type { COMPAGNIE, LOCATAIRE, PRESTATAIRE, PARTICULIER, AUTRE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 15)
    private String code;

    @Column(name = "raison_sociale", nullable = false, length = 150)
    private String raisonSociale;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_client", nullable = false, length = 20)
    private Type typeClient;

    @Column(name = "matricule_fiscal", length = 30)
    private String matriculeFiscal;

    @Column(length = 150)
    private String email;

    @Column(length = 20)
    private String telephone;

    @Column(length = 250)
    private String adresse;

    /** The airline, when the customer is an airline (shared table of the operations module). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "compagnie_id")
    private CompagnieAerienne compagnie;

    @Column(nullable = false)
    private Boolean actif = true;
}
