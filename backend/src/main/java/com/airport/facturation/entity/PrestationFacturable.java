package com.airport.facturation.entity;

import com.airport.operations.entity.Vol;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/** A service done for a customer, waiting to be invoiced (landing, parking of an aircraft...). */
@Entity
@Table(name = "prestation_facturable")
@Getter
@Setter
@NoArgsConstructor
public class PrestationFacturable {

    public enum Statut { A_FACTURER, FACTUREE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private ClientFacturation client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bareme_id", nullable = false)
    private BaremeTarifaire bareme;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vol_id")
    private Vol vol;

    @Column(name = "date_prestation", nullable = false)
    private LocalDate datePrestation;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal quantite;

    @Column(length = 200)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "facture_id")
    private Facture facture;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Statut statut = Statut.A_FACTURER;
}
