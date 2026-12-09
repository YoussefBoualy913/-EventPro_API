
package com.eventpro.service;

import com.eventpro.dto.request.auth.*;
import com.eventpro.dto.response.auth.AuthResponse;


import com.eventpro.entity.Client;
import com.eventpro.entity.Organisateur;
import com.eventpro.entity.Utilisateur;
import com.eventpro.entity.enums.Role;
import com.eventpro.exception.EmailAlreadyExistsException;
import com.eventpro.exception.UserNotFoundException;
import com.eventpro.repository.UtilisateurRepository;

import com.eventpro.security.RotatedRefreshToken;
import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    // Inscription d'un client
    public AuthResponse registerClient(
            ClientRegisterRequest request) {

        if (utilisateurRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException(
                    "Cette adresse email est déjà utilisée"
            );
        }

        Client client = Client.builder()
                .nom(request.nom())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.CLIENT)
                .build();

        utilisateurRepository.save(client);

        return generateTokens(client);
    }

    // Inscription d'un organisateur
    public AuthResponse registerOrganisateur(
            OrganisateurRegisterRequest request) {

        if (utilisateurRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException(
                    "Cette adresse email est déjà utilisée"
            );
        }

        Organisateur organisateur = Organisateur.builder()
                .nom(request.nom())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.ORGANISATEUR)
                .nomOrganisation(request.nomOrganisation())
                .build();

        utilisateurRepository.save(organisateur);

        return generateTokens(organisateur);
    }

    // Connexion
    public AuthResponse login(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                )
        );

        Utilisateur utilisateur = utilisateurRepository
                .findByEmail(request.email())
                .orElseThrow(() -> new UserNotFoundException(
                        "Utilisateur introuvable"
                ));

        return generateTokens(utilisateur);
    }

    // Renouvellement des tokens
    public AuthResponse refresh(RefreshRequest request) {

        RotatedRefreshToken rotated =
                refreshTokenService.rotateRefreshToken(
                        request.refreshToken()
                );

        String accessToken = jwtService.generateAccessToken(
                rotated.utilisateur()
        );

        return new AuthResponse(
                accessToken,
                rotated.rawToken(),
                "Bearer",
                jwtService.getAccessTokenExpirationMs()
        );
    }

    // Déconnexion
    public void logout(LogoutRequest request) {

        refreshTokenService.revokeRefreshToken(
                request.refreshToken()
        );
    }

    // Génération du couple de tokens
    private AuthResponse generateTokens(Utilisateur utilisateur) {

        String accessToken =
                jwtService.generateAccessToken(utilisateur);

        String refreshToken =
                refreshTokenService.createRefreshToken(utilisateur);

        return new AuthResponse(
                accessToken,
                refreshToken,
                "Bearer",
                jwtService.getAccessTokenExpirationMs()
        );
    }
}
