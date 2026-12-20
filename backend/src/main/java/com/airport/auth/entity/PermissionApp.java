package com.airport.auth.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * One action allowed in the application, for example "VOLS_GERER" (manage flights).
 * Table "permission_app" (V104). Roles receive permissions through "role_permission".
 *
 * The backend checks permissions (@PreAuthorize("hasAuthority('VOLS_GERER')")),
 * never role names: a new role is configured in the database only.
 */
@Entity
@Table(name = "permission_app")
public class PermissionApp {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false, length = 150)
    private String libelle;

    /** Functional area: ADMINISTRATION, OPERATIONS, RH, INCIDENTS, PASSAGERS. */
    @Column(nullable = false, length = 30)
    private String module;

    protected PermissionApp() {
        // Required by JPA
    }

    public PermissionApp(String code, String libelle, String module) {
        this.code = code;
        this.libelle = libelle;
        this.module = module;
    }

    public Long getId() { return id; }

    public String getCode() { return code; }

    public String getLibelle() { return libelle; }

    public String getModule() { return module; }
}
