package com.airport.operations.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * An airline. Table "compagnie_aerienne" (V1, completed in V106).
 * Shared table: used by flights, aircraft, crews and the passenger module.
 */
@Entity
@Table(name = "compagnie_aerienne")
public class CompagnieAerienne {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Two or three letter airline code, for example "TU" for Tunisair. */
    @Column(name = "code_iata", nullable = false, unique = true, length = 3)
    private String codeIata;

    /** Three or four letter ICAO code, for example "TAR". */
    @Column(name = "code_oaci", unique = true, length = 4)
    private String codeOaci;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(length = 60)
    private String pays;

    @Column(nullable = false)
    private Boolean actif = true;

    public CompagnieAerienne() {
        // Required by JPA
    }

    public Long getId() { return id; }

    public String getCodeIata() { return codeIata; }
    public void setCodeIata(String codeIata) { this.codeIata = codeIata; }

    public String getCodeOaci() { return codeOaci; }
    public void setCodeOaci(String codeOaci) { this.codeOaci = codeOaci; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPays() { return pays; }
    public void setPays(String pays) { this.pays = pays; }

    public Boolean getActif() { return actif; }
    public void setActif(Boolean actif) { this.actif = actif; }
}
