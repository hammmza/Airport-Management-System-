package com.airport.maintenance.entity;

import com.airport.operations.entity.Terminal;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/** A piece of airport equipment (inventory). */
@Entity
@Table(name = "equipement")
@Getter
@Setter
@NoArgsConstructor
public class Equipement {

    public enum Type { BALISAGE, PASSERELLE, TAPIS_BAGAGE, ESCALIER_MECANIQUE, ASCENSEUR, CLIMATISATION, ELECTRIQUE,
        INFORMATIQUE, SURETE, INCENDIE, AUTRE }
    public enum Criticite { BASSE, MOYENNE, HAUTE, CRITIQUE }
    public enum Statut { EN_SERVICE, EN_PANNE, EN_MAINTENANCE, HORS_SERVICE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Column(nullable = false, length = 120)
    private String nom;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_equipement", nullable = false, length = 20)
    private Type typeEquipement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "terminal_id")
    private Terminal terminal;

    @Column(length = 150)
    private String localisation;

    @Column(name = "numero_serie", length = 60)
    private String numeroSerie;

    @Column(length = 100)
    private String fabricant;

    @Column(name = "date_mise_service")
    private LocalDate dateMiseService;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Criticite criticite;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Statut statut = Statut.EN_SERVICE;

    @Column(name = "date_derniere_maintenance")
    private LocalDate dateDerniereMaintenance;
}
