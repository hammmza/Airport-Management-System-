package com.airport.maintenance.entity;

import com.airport.rh.entity.Employe;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** An employee taking part in an emergency drill (listed once per drill). */
@Entity
@Table(name = "participant_exercice_urgence")
@Getter
@Setter
@NoArgsConstructor
public class ParticipantExerciceUrgence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exercice_id", nullable = false)
    private ExerciceUrgence exercice;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employe_id", nullable = false)
    private Employe employe;

    @Column(name = "role_exercice", length = 80)
    private String roleExercice;

    private Boolean present;
}
