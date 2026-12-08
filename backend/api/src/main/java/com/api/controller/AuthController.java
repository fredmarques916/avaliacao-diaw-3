package com.api.controller;

import com.api.dto.AuthDtos;
import com.api.security.CustomUserDetails;
import com.api.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "sistema-matriculas-api");
    }

    @PostMapping("/auth/login")
    public ResponseEntity<AuthDtos.LoginResponse> autenticar(@Valid @RequestBody AuthDtos.LoginRequest credenciais) {
        return ResponseEntity.ok(authService.login(credenciais));
    }

    @GetMapping("/auth/me")
    public ResponseEntity<AuthDtos.UsuarioLogadoResponse> perfilAtual(
            @AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(authService.toUsuarioLogado(principal.getUsuario()));
    }
}
