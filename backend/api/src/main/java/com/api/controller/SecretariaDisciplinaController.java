package com.api.controller;

import com.api.dto.DisciplinaDtos;
import com.api.service.DisciplinaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/secretaria/disciplinas")
public class SecretariaDisciplinaController {

    private final DisciplinaService service;

    public SecretariaDisciplinaController(DisciplinaService service) {
        this.service = service;
    }

    @GetMapping
    public List<DisciplinaDtos.DisciplinaResponse> listar(@RequestParam(required = false) String semestre) {
        return service.listarTodas(semestre);
    }

    @GetMapping("/{id}")
    public DisciplinaDtos.DisciplinaResponse detalhar(@PathVariable String id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<DisciplinaDtos.DisciplinaResponse> cadastrar(
            @Valid @RequestBody DisciplinaDtos.DisciplinaRequest body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(body));
    }

    @PutMapping("/{id}")
    public DisciplinaDtos.DisciplinaResponse editar(@PathVariable String id,
                                                    @Valid @RequestBody DisciplinaDtos.DisciplinaRequest body) {
        return service.atualizar(id, body);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> remover(@PathVariable String id) {
        service.excluir(id);
        return Map.of("message", "Disciplina removida com sucesso.");
    }
}
