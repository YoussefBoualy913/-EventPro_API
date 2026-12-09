
package com.eventpro.service;

import com.eventpro.entity.RefreshToken;
import com.eventpro.entity.Utilisateur;
import com.eventpro.repository.RefreshTokenRepository;
import com.eventpro.security.RotatedRefreshToken;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${jwt.refresh-token-expiration-ms}")
    private long refreshTokenExpirationMs;

    // Créer un nouveau refresh token
    @Transactional
    public String createRefreshToken(Utilisateur utilisateur) {


        String rawToken = generateSecureToken();


        String tokenHash = hashToken(rawToken);

        RefreshToken refreshToken = RefreshToken.builder()
                .utilisateur(utilisateur)
                .tokenHash(tokenHash)
                .createdAt(Instant.now())
                .expiresAt(
                        Instant.now().plus(
                                refreshTokenExpirationMs,
                                ChronoUnit.MILLIS
                        )
                )
                .revoked(false)
                .build();

        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }

    // Renouveler un refresh token
    @Transactional
    public RotatedRefreshToken rotateRefreshToken(String rawToken) {

        String tokenHash = hashToken(rawToken);

        RefreshToken oldToken = refreshTokenRepository
                .findByTokenHashForUpdate(tokenHash)
                .orElseThrow(() ->
                        new BadCredentialsException(
                                "Refresh token invalide"
                        )
                );


        if (oldToken.isRevoked()) {
            throw new BadCredentialsException(
                    "Refresh token déjà révoqué"
            );
        }


        if (oldToken.getExpiresAt().isBefore(Instant.now())) {
            throw new BadCredentialsException(
                    "Refresh token expiré"
            );
        }


        Utilisateur utilisateur = oldToken.getUtilisateur();


        oldToken.setRevoked(true);

        refreshTokenRepository.save(oldToken);


        String newRawToken = createRefreshToken(utilisateur);


        return new RotatedRefreshToken(
                utilisateur,
                newRawToken
        );
    }

    // Révoquer un refresh token à la déconnexion
    @Transactional
    public void revokeRefreshToken(String rawToken) {

        String tokenHash = hashToken(rawToken);

        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenHashForUpdate(tokenHash)
                .orElseThrow(() ->
                        new BadCredentialsException(
                                "Refresh token invalide"
                        )
                );

        refreshToken.setRevoked(true);

        refreshTokenRepository.save(refreshToken);
    }

    // Générer un token cryptographiquement aléatoire
    private String generateSecureToken() {

        byte[] randomBytes = new byte[64];

        secureRandom.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }

    // Calculer le SHA-256 du token
    private String hashToken(String rawToken) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    rawToken.getBytes(StandardCharsets.UTF_8)
            );

            return java.util.HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 indisponible",
                    exception
            );
        }
    }
}
