
package com.eventpro.dto.request.auth;

import jakarta.validation.constraints.NotBlank;

public record LogoutRequest(

        @NotBlank(message = "Le Refresh Token est obligatoire")
        String refreshToken

) {}
