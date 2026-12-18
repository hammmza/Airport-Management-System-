package com.airport.rh.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/** A skill held by an employee; it expires validiteMois after it was obtained. */
@Entity
@Table(name = "employe_competence")
@Getter
@Setter
@NoArgsConstructor
public class EmployeCompetence {

    public enum Niveau { DEBUTANT, CONFIRME, EXPERT }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employe_id", nullable = false)
    private Employe employe;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "competence_id", nullable = false)
    private Competence competence;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Niveau niveau;

    @Column(name = "date_obtention", nullable = false)
    private LocalDate dateObtention;

    @Column(name = "date_expiration")
    private LocalDate dateExpiration;

    public boolean estValideLe(LocalDate jour) {
        return !dateObtention.isAfter(jour) && (dateExpiration == null || !dateExpiration.isBefore(jour));
    }
}
