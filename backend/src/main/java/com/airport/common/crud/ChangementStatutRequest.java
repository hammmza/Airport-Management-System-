package com.airport.common.crud;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Body of the "change status" actions of every module:
 *   POST /api/operations/vols/12/statut  { "statut": "RETARDE", "commentaire": "Météo" }
 */
public record ChangementStatutRequest(
        @NotBlank(message = "Le nouveau statut est obligatoire")
        String statut,

        @Size(max = 300)
        String commentaire
) {
}
