package com.igc.backend.controller;

import com.igc.backend.dto.request.LoginRequest;
import com.igc.backend.dto.response.LoginResponse;
import com.igc.backend.service.auth.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoints de autenticación.
 *
 * <p>Actualmente expone el login que valida credenciales y devuelve el JWT que el frontend
 * debe enviar en el header {@code Authorization: Bearer <token>}.</p>
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}