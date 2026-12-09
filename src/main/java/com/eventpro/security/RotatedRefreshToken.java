
package com.eventpro.security;


import com.eventpro.entity.Utilisateur;

public record RotatedRefreshToken(
        Utilisateur utilisateur,
        String rawToken
) {
}
