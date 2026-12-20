package com.airport.passengers.dto;

import com.airport.passengers.entity.ModePaiement;
import jakarta.validation.constraints.NotNull;

/**
 * Payment request payload.
 * Card numbers are never sent or stored: the amount is computed server-side
 * from the reservation, and "simulerRefus" allows testing declined transactions.
 */
public record PaiementRequest(
        @NotNull(message = "Le mode de paiement est obligatoire")
        ModePaiement mode,

        boolean simulerRefus
) {
}
