package com.api.dto;

import com.api.model.enums.PerfilUsuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public final class UsuarioDtos {

    private UsuarioDtos() {
    }

    public record UsuarioCreateRequest(
            @NotBlank(message = "Nome é obrigatório.") String nome,
            @NotBlank(message = "Username é obrigatório.") String username,
            @NotBlank(message = "E-mail é obrigatório.") @Email(message = "E-mail inválido.") String email,
            @NotBlank(message = "Senha é obrigatória.") @Size(min = 6, message = "Senha deve ter ao menos 6 caracteres.") String senha,
            String registroAcademico,
            String cursoId,
            String departamento,
            String titulacao
    ) {
    }

    public record UsuarioUpdateRequest(
            @NotBlank(message = "Nome é obrigatório.") String nome,
            @NotBlank(message = "Username é obrigatório.") String username,
            @NotBlank(message = "E-mail é obrigatório.") @Email(message = "E-mail inválido.") String email,
            String senha,
            String registroAcademico,
            String cursoId,
            String departamento,
            String titulacao,
            Boolean ativo
    ) {
    }

    public record UsuarioResponse(
            String id,
            String nome,
            String username,
            String email,
            PerfilUsuario perfil,
            String registroAcademico,
            String cursoId,
            String cursoNome,
            String departamento,
            String titulacao,
            boolean ativo,
            LocalDateTime criadoEm
    ) {
    }
}
