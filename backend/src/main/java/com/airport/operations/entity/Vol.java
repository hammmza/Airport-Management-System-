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

import java.time.LocalDateTime;

/**
 * A flight. Table "vol" (V1, completed in V106 with the aircraft and the actual times).
 *
 * Shared table: the passenger module (reservations, seats, boarding) references a flight
 * by its id and reads it through VolService.findEntity(). Its getters must not change.
 * Flights are created and modified by the operations module (VolAdminService).
 */
@Entity
@Table(name = "vol")
public class Vol {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_vol", nullable = false, length = 10)
    private String numeroVol;

    /** Many flights belong to one airline. LAZY = loaded only when needed. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "compagnie_id", nullable = false)
    private CompagnieAerienne compagnie;

    /** The aircraft, chosen by operations (optional: may be unknown when the flight is created). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "avion_id")
    private Avion avion;

    @Column(name = "aeroport_depart", nullable = false, length = 60)
    private String aeroportDepart;

    @Column(name = "aeroport_arrivee", nullable = false, length = 60)
    private String aeroportArrivee;

    @Column(name = "date_heure_depart", nullable = false)
    private LocalDateTime dateHeureDepart;

    @Column(name = "date_heure_arrivee", nullable = false)
    private LocalDateTime dateHeureArrivee;

    /** Actual times, filled when the flight leaves (PARTI) and lands (ARRIVE). */
    @Column(name = "date_heure_depart_reelle")
    private LocalDateTime dateHeureDepartReelle;

    @Column(name = "date_heure_arrivee_reelle")
    private LocalDateTime dateHeureArriveeReelle;

    @Column(nullable = false)
    private Integer capacite;

    /** Stored as text ("PROGRAMME"...) instead of a number, so the table stays readable. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutVol statut = StatutVol.PROGRAMME;

    public Vol() {
        // Required by JPA
    }

    public Long getId() { return id; }

    public String getNumeroVol() { return numeroVol; }
    public void setNumeroVol(String numeroVol) { this.numeroVol = numeroVol; }

    public CompagnieAerienne getCompagnie() { return compagnie; }
    public void setCompagnie(CompagnieAerienne compagnie) { this.compagnie = compagnie; }

    public Avion getAvion() { return avion; }
    public void setAvion(Avion avion) { this.avion = avion; }

    public String getAeroportDepart() { return aeroportDepart; }
    public void setAeroportDepart(String aeroportDepart) { this.aeroportDepart = aeroportDepart; }

    public String getAeroportArrivee() { return aeroportArrivee; }
    public void setAeroportArrivee(String aeroportArrivee) { this.aeroportArrivee = aeroportArrivee; }

    public LocalDateTime getDateHeureDepart() { return dateHeureDepart; }
    public void setDateHeureDepart(LocalDateTime dateHeureDepart) { this.dateHeureDepart = dateHeureDepart; }

    public LocalDateTime getDateHeureArrivee() { return dateHeureArrivee; }
    public void setDateHeureArrivee(LocalDateTime dateHeureArrivee) { this.dateHeureArrivee = dateHeureArrivee; }

    public LocalDateTime getDateHeureDepartReelle() { return dateHeureDepartReelle; }
    public void setDateHeureDepartReelle(LocalDateTime value) { this.dateHeureDepartReelle = value; }

    public LocalDateTime getDateHeureArriveeReelle() { return dateHeureArriveeReelle; }
    public void setDateHeureArriveeReelle(LocalDateTime value) { this.dateHeureArriveeReelle = value; }

    public Integer getCapacite() { return capacite; }
    public void setCapacite(Integer capacite) { this.capacite = capacite; }

    public StatutVol getStatut() { return statut; }
    public void setStatut(StatutVol statut) { this.statut = statut; }
}
