package com.airport.fret.entity;

import com.airport.operations.entity.CompagnieAerienne;
import com.airport.operations.entity.Vol;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/** A freight shipment, identified by its air waybill number (LTA). */
@Entity
@Table(name = "expedition_fret")
@Getter
@Setter
@NoArgsConstructor
public class ExpeditionFret {

    public enum Nature { GENERAL, PERISSABLE, DANGEREUX, VALEUR, ANIMAUX_VIVANTS, POSTE }

    /**
     * RECUE -> CONTROLEE -> CHARGEE -> EN_TRANSIT -> ARRIVEE -> LIVREE.
     * BLOQUEE (problem found) from RECUE or CONTROLEE, and back to CONTROLEE once solved.
     */
    public enum Statut {
        RECUE, CONTROLEE, CHARGEE, EN_TRANSIT, ARRIVEE, LIVREE, BLOQUEE;

        private static final Map<Statut, Set<Statut>> SUIVANTS = Map.of(
                RECUE, EnumSet.of(CONTROLEE, BLOQUEE),
                CONTROLEE, EnumSet.of(CHARGEE, BLOQUEE),
                CHARGEE, EnumSet.of(EN_TRANSIT),
                EN_TRANSIT, EnumSet.of(ARRIVEE),
                ARRIVEE, EnumSet.of(LIVREE),
                LIVREE, EnumSet.noneOf(Statut.class),
                BLOQUEE, EnumSet.of(CONTROLEE));

        public boolean peutPasserA(Statut suivant) {
            return SUIVANTS.get(this).contains(suivant);
        }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_lta", nullable = false, unique = true, length = 12)
    private String numeroLta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "compagnie_id", nullable = false)
    private CompagnieAerienne compagnie;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vol_id")
    private Vol vol;

    @Column(nullable = false, length = 150)
    private String expediteur;

    @Column(nullable = false, length = 150)
    private String destinataire;

    @Column(nullable = false, length = 60)
    private String origine;

    @Column(nullable = false, length = 60)
    private String destination;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Nature nature;

    @Column(name = "nombre_colis", nullable = false)
    private Integer nombreColis;

    @Column(name = "poids_kg", nullable = false, precision = 10, scale = 2)
    private BigDecimal poidsKg;

    @Column(name = "volume_m3", precision = 8, scale = 3)
    private BigDecimal volumeM3;

    @Column(name = "declaration_dangereuse", nullable = false)
    private Boolean declarationDangereuse = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Statut statut = Statut.RECUE;

    @Column(name = "date_reception", nullable = false)
    private LocalDateTime dateReception;

    @Column(length = 300)
    private String commentaire;
}
