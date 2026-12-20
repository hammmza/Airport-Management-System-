package com.airport.parking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A numbered space of a car park (can be booked in advance). */
@Entity
@Table(name = "place_parking")
@Getter
@Setter
@NoArgsConstructor
public class PlaceParking {

    public enum Type { STANDARD, PMR, ELECTRIQUE, MOTO }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parking_id", nullable = false)
    private ParkingVoiture parking;

    @Column(nullable = false, length = 10)
    private String numero;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_place", nullable = false, length = 20)
    private Type typePlace = Type.STANDARD;

    @Column(nullable = false)
    private Boolean active = true;
}
