package com.airport.auth.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;

/**
 * An account that can log in (table "utilisateur", V1 + V104).
 * Student B also uses it for the optional link passager -> utilisateur.
 * Its roles give its permissions (utilisateur -> utilisateur_role -> role -> role_permission).
 */
@Entity
@Table(name = "utilisateur")
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false, length = 80)
    private String nom;

    @Column(nullable = false, length = 80)
    private String prenom;

    @Column(nullable = false)
    private Boolean actif = true;

    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    /**
     * BCrypt hash of the password (never the password itself).
     * NULL = the account cannot log in yet (see AccountPasswordInitializer).
     */
    @Column(name = "mot_de_passe_hash", length = 100)
    private String motDePasseHash;

    @Column(name = "derniere_connexion")
    private LocalDateTime derniereConnexion;

    /** Many users have many roles, through the join table utilisateur_role. */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "utilisateur_role",
            joinColumns = @JoinColumn(name = "utilisateur_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new HashSet<>();

    protected Utilisateur() {
        // Required by JPA
    }

    public Utilisateur(String email, String nom, String prenom) {
        this.email = email;
        this.nom = nom;
        this.prenom = prenom;
    }

    /** Called by JPA just before the first INSERT. */
    @PrePersist
    void onCreate() {
        if (dateCreation == null) {
            dateCreation = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public Boolean getActif() { return actif; }
    public void setActif(Boolean actif) { this.actif = actif; }

    public LocalDateTime getDateCreation() { return dateCreation; }

    public Set<Role> getRoles() { return roles; }

    public String getMotDePasseHash() { return motDePasseHash; }
    public void setMotDePasseHash(String motDePasseHash) { this.motDePasseHash = motDePasseHash; }

    public LocalDateTime getDerniereConnexion() { return derniereConnexion; }
    public void setDerniereConnexion(LocalDateTime derniereConnexion) { this.derniereConnexion = derniereConnexion; }

    /** Codes of the permissions given by all the roles of this user, without duplicates. */
    public Set<String> getPermissionCodes() {
        Set<String> codes = new TreeSet<>();
        for (Role role : roles) {
            for (PermissionApp permission : role.getPermissions()) {
                codes.add(permission.getCode());
            }
        }
        return codes;
    }

    public Set<String> getRoleCodes() {
        Set<String> codes = new TreeSet<>();
        for (Role role : roles) {
            codes.add(role.getCode());
        }
        return codes;
    }

    /** Full name used in lists and drop-downs. */
    public String getNomComplet() {
        return prenom + " " + nom;
    }
}
