
package com.eventpro.controller;


import com.eventpro.dto.request.auth.*;
import com.eventpro.dto.response.auth.AuthResponse;
import com.eventpro.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;


@PostMapping("/register/client")
public ResponseEntity<AuthResponse> registerClient(
        @Valid @RequestBody ClientRegisterRequest request) {

    return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(authService.registerClient(request));
}

@PostMapping("/register/organisateur")
public ResponseEntity<AuthResponse> registerOrganisateur(
        @Valid @RequestBody OrganisateurRegisterRequest request) {

    return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(authService.registerOrganisateur(request));
}


    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse response = authService.login(request);

        return ResponseEntity.ok(response);
    }


    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            @Valid @RequestBody RefreshRequest request) {

        AuthResponse response = authService.refresh(request);

        return ResponseEntity.ok(response);
    }


    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @Valid @RequestBody LogoutRequest request) {

        authService.logout(request);

        return ResponseEntity.noContent().build();
    }
}
