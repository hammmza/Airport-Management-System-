package com.airport.facturation.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * The lease of a commercial unit under a contract: fixed rent + charges, plus a variable
 * rent = percentage of the tenant's turnover (declared in rapport_ventes_locataire).
 */
@Entity
@Table(name = "bail_commercial")
@Getter
@Setter
@NoArgsConstructor
public class BailCommercial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contrat_id", nullable = false)
    private ContratCommercial contrat;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "local_id", nullable = false)
    private LocalCommercial local;

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin;

    @Column(name = "loyer_mensuel", nullable = false, precision = 12, scale = 3)
    private BigDecimal loyerMensuel;

    @Column(name = "charges_mensuelles", nullable = false, precision = 12, scale = 3)
    private BigDecimal chargesMensuelles = BigDecimal.ZERO;

    @Column(name = "pourcentage_ca", nullable = false, precision = 5, scale = 2)
    private BigDecimal pourcentageCa = BigDecimal.ZERO;

    @Column(name = "depot_garantie", nullable = false, precision = 12, scale = 3)
    private BigDecimal depotGarantie = BigDecimal.ZERO;
}
