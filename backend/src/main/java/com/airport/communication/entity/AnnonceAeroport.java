package com.airport.communication.entity;

import com.airport.operations.entity.Vol;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** A public announcement, displayed (screens, website) between debutDiffusion and finDiffusion. */
@Entity
@Table(name = "annonce_aeroport")
@Getter
@Setter
@NoArgsConstructor
public class AnnonceAeroport {

    public enum Type { INFORMATION, RETARD, EMBARQUEMENT, SECURITE, URGENCE }

    public enum Priorite { NORMALE, HAUTE, CRITIQUE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String titre;

    @Column(nullable = false, length = 1000)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_annonce", nullable = false, length = 20)
    private Type typeAnnonce;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Priorite priorite = Priorite.NORMALE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vol_id")
    private Vol vol;

    @Column(name = "debut_diffusion", nullable = false)
    private LocalDateTime debutDiffusion;

    @Column(name = "fin_diffusion", nullable = false)
    private LocalDateTime finDiffusion;

    @Column(nullable = false)
    private Boolean active = true;

    @Column(length = 150)
    private String auteur;

    public boolean estDiffuseeLe(LocalDateTime instant) {
        return Boolean.TRUE.equals(active) && !instant.isBefore(debutDiffusion) && instant.isBefore(finDiffusion);
    }
}
