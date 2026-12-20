package com.airport.publicapi;

import com.airport.passengers.entity.ClasseVoyage;
import com.airport.passengers.entity.ModePaiement;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class PublicDtos {

    private PublicDtos() {
    }

    public record PublicVolResponse(
            Long id,
            String numeroVol,
            String compagnieCode,
            String compagnieNom,
            String aeroportDepart,
            String aeroportArrivee,
            LocalDateTime dateHeureDepart,
            LocalDateTime dateHeureArrivee,
            Integer capacite,
            String statut,
            String terminal,
            String porte,
            String direction
    ) {
    }

    public record PublicCompagnieResponse(
            Long id,
            String codeIata,
            String codeOaci,
            String nom,
            String pays
    ) {
    }

    public record GuestBookingRequest(
            @NotNull(message = "Le vol est obligatoire")
            Long volId,
            @NotNull(message = "La classe est obligatoire")
            ClasseVoyage classe,
            Long siegeId,
            @NotBlank(message = "Le nom est obligatoire")
            @Size(max = 80)
            String nom,
            @NotBlank(message = "Le prénom est obligatoire")
            @Size(max = 80)
            String prenom,
            @NotBlank(message = "L'email est obligatoire")
            @Email(message = "Email invalide")
            @Size(max = 150)
            String email,
            @Pattern(regexp = "^$|^[+0-9 ]{8,20}$", message = "Téléphone invalide")
            String telephone,
            @Past(message = "La date de naissance doit être dans le passé")
            LocalDate dateNaissance,
            @Size(max = 60)
            String nationalite,
            @Pattern(regexp = "^$|^[A-Z0-9]{6,20}$", message = "Passeport : 6 à 20 caractères alphanumériques majuscules")
            String numeroPasseport,
            @NotNull(message = "Le mode de paiement est obligatoire")
            ModePaiement modePaiement,
            @Size(max = 64)
            String idempotencyKey
    ) {
    }

    public record GuestBookingResponse(
            String reference,
            String numeroBillet,
            String nomPassager,
            String numeroVol,
            String compagnieNom,
            String aeroportDepart,
            String aeroportArrivee,
            LocalDateTime dateHeureDepart,
            String classe,
            BigDecimal montant,
            String statutReservation,
            String siege,
            boolean confirmee
    ) {
    }

    public record PublicContactRequest(
            @NotBlank(message = "Le nom est obligatoire")
            @Size(max = 100)
            String nom,
            @NotBlank(message = "L'email est obligatoire")
            @Email(message = "Email invalide")
            @Size(max = 150)
            String email,
            @Size(max = 40)
            String categorie,
            @NotBlank(message = "Le sujet est obligatoire")
            @Size(max = 120)
            String sujet,
            @NotBlank(message = "Le message est obligatoire")
            @Size(max = 2000)
            String message
    ) {
    }

    public record PublicContactResponse(
            String reference,
            String status,
            String message
    ) {
    }
}
