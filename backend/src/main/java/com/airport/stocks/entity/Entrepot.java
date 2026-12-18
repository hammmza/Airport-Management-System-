package com.airport.stocks.entity;

import com.airport.operations.entity.Terminal;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A warehouse (central store, workshop store, fuel depot...). */
@Entity
@Table(name = "entrepot")
@Getter
@Setter
@NoArgsConstructor
public class Entrepot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String code;

    @Column(nullable = false, length = 100)
    private String nom;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "terminal_id")
    private Terminal terminal;

    @Column(length = 200)
    private String adresse;

    @Column(nullable = false)
    private Boolean actif = true;
}
