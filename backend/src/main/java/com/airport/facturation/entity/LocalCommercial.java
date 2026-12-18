package com.airport.facturation.entity;

import com.airport.operations.entity.Terminal;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** A shop, restaurant or office rented to a tenant. Never leased twice on overlapping periods. */
@Entity
@Table(name = "local_commercial")
@Getter
@Setter
@NoArgsConstructor
public class LocalCommercial {

    public enum Type { BOUTIQUE, RESTAURANT, BUREAU, COMPTOIR, ENTREPOT }

    public enum Statut { LIBRE, LOUE, EN_TRAVAUX }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String code;

    @Column(nullable = false, length = 100)
    private String designation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "terminal_id")
    private Terminal terminal;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_local", nullable = false, length = 20)
    private Type typeLocal;

    @Column(name = "surface_m2", nullable = false, precision = 8, scale = 2)
    private BigDecimal surfaceM2;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Statut statut = Statut.LIBRE;
}
