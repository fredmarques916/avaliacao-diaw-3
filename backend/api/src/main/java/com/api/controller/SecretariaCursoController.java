package com.api.controller;

import com.api.dto.CursoDtos;
import com.api.service.CursoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/secretaria/cursos")
public class SecretariaCursoController {

    private final CursoService service;

    public SecretariaCursoController(CursoService service) {
        this.service = service;
    }

    @GetMapping
    public List<CursoDtos.CursoResponse> todos() {
        return service.listarTodos();
    }

    @GetMapping("/{id}")
    public CursoDtos.CursoResponse porId(@PathVariable String id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<CursoDtos.CursoResponse> cadastrar(@Valid @RequestBody CursoDtos.CursoRequest body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(body));
    }

    @PutMapping("/{id}")
    public CursoDtos.CursoResponse editar(@PathVariable String id,
                                          @Valid @RequestBody CursoDtos.CursoRequest body) {
        return service.atualizar(id, body);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> remover(@PathVariable String id) {
        service.excluir(id);
        return Map.of("message", "Curso removido com sucesso.");
    }
}
