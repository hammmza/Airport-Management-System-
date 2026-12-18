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

/** An apron vehicle (tug, fuel truck, bus...). It cannot do two ground tasks at the same time. */
@Entity
@Table(name = "engin_piste")
@Getter
@Setter
@NoArgsConstructor
public class EnginPiste {

    public enum Type { TRACTEUR, PASSERELLE, CAMION_CARBURANT, BUS_PISTE, CHARGEUR }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_engin", nullable = false, length = 20)
    private Type typeEngin;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "societe_handling_id")
    private SocieteHandling societe;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutRessource statut = StatutRessource.DISPONIBLE;
}
