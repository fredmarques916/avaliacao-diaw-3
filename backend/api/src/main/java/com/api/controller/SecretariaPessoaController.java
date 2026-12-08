package com.api.controller;

import com.api.dto.UsuarioDtos;
import com.api.model.enums.PerfilUsuario;
import com.api.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/secretaria")
public class SecretariaPessoaController {

    private final UsuarioService usuarios;

    public SecretariaPessoaController(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @GetMapping("/professores")
    public List<UsuarioDtos.UsuarioResponse> professores() {
        return usuarios.listarPorPerfil(PerfilUsuario.PROFESSOR);
    }

    @PostMapping("/professores")
    public ResponseEntity<UsuarioDtos.UsuarioResponse> criarProfessor(
            @Valid @RequestBody UsuarioDtos.UsuarioCreateRequest body) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(usuarios.criar(body, PerfilUsuario.PROFESSOR));
    }

    @PutMapping("/professores/{id}")
    public UsuarioDtos.UsuarioResponse atualizarProfessor(
            @PathVariable String id,
            @Valid @RequestBody UsuarioDtos.UsuarioUpdateRequest body) {
        return usuarios.atualizar(id, body, PerfilUsuario.PROFESSOR);
    }

    @DeleteMapping("/professores/{id}")
    public Map<String, String> removerProfessor(@PathVariable String id) {
        usuarios.excluir(id, PerfilUsuario.PROFESSOR);
        return Map.of("message", "Professor removido com sucesso.");
    }

    @GetMapping("/alunos")
    public List<UsuarioDtos.UsuarioResponse> alunos() {
        return usuarios.listarPorPerfil(PerfilUsuario.ALUNO);
    }

    @PostMapping("/alunos")
    public ResponseEntity<UsuarioDtos.UsuarioResponse> criarAluno(
            @Valid @RequestBody UsuarioDtos.UsuarioCreateRequest body) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(usuarios.criar(body, PerfilUsuario.ALUNO));
    }

    @PutMapping("/alunos/{id}")
    public UsuarioDtos.UsuarioResponse atualizarAluno(
            @PathVariable String id,
            @Valid @RequestBody UsuarioDtos.UsuarioUpdateRequest body) {
        return usuarios.atualizar(id, body, PerfilUsuario.ALUNO);
    }

    @DeleteMapping("/alunos/{id}")
    public Map<String, String> removerAluno(@PathVariable String id) {
        usuarios.excluir(id, PerfilUsuario.ALUNO);
        return Map.of("message", "Aluno removido com sucesso.");
    }
}
