package com.eventpro.dto.request.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ClientRegisterRequest(

        @NotBlank(message = "Le nom est obligatoire")
        String nom,

        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "Email invalide")
        String email,

        @NotBlank(message = "Le mot de passe est obligatoire")
        @Size(min = 8, max = 72)
        String password,

         @NotBlank(message = "Le téléphone est obligatoire")
         @Pattern(regexp = "^[0-9+().\\-\\s]{8,20}$", message = "Le numéro de téléphone est invalide")
         String telephone

) {}