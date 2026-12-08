package com.api.dto;

import com.api.model.enums.PerfilUsuario;
import jakarta.validation.constraints.NotBlank;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record LoginRequest(
            @NotBlank(message = "Informe o usuário ou e-mail.") String login,
            @NotBlank(message = "Informe a senha.") String senha
    ) {
    }

    public record UsuarioLogadoResponse(
            String id,
            String nome,
            String username,
            String email,
            PerfilUsuario perfil,
            String registroAcademico,
            String cursoId,
            String cursoNome,
            String departamento,
            String titulacao
    ) {
    }

    public record LoginResponse(
            String token,
            String tipo,
            UsuarioLogadoResponse usuario
    ) {
    }
}
