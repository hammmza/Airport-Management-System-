package com.airport.maintenance.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** One step of the history of an incident. */
@Entity
@Table(name = "action_incident")
@Getter
@Setter
@NoArgsConstructor
public class ActionIncident {

    public enum Type { DECLARATION, PRISE_EN_CHARGE, COMMENTAIRE, RESOLUTION, CLOTURE, REOUVERTURE, ANNULATION }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "incident_id", nullable = false)
    private Incident incident;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_action", nullable = false, length = 20)
    private Type typeAction;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, length = 150)
    private String auteur;

    @Column(name = "date_action", nullable = false)
    private LocalDateTime dateAction;
}
