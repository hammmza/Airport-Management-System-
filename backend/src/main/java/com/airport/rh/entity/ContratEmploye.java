package com.airport.rh.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/** An employment contract. A CDI has no end date; the contracts of an employee never overlap. */
@Entity
@Table(name = "contrat_employe")
@Getter
@Setter
@NoArgsConstructor
public class ContratEmploye {

    public enum Type { CDI, CDD, STAGE, INTERIM }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employe_id", nullable = false)
    private Employe employe;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_contrat", nullable = false, length = 10)
    private Type typeContrat;

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin")
    private LocalDate dateFin;

    @Column(name = "salaire_mensuel", nullable = false, precision = 12, scale = 3)
    private BigDecimal salaireMensuel;
}
