package com.api.controller;

import com.api.dto.DisciplinaDtos;
import com.api.dto.MatriculaDtos;
import com.api.security.CustomUserDetails;
import com.api.service.ProfessorService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/professor")
public class ProfessorController {

    private final ProfessorService professorService;

    public ProfessorController(ProfessorService professorService) {
        this.professorService = professorService;
    }

    @GetMapping("/disciplinas")
    public ResponseEntity<List<DisciplinaDtos.DisciplinaResponse>> turmasMinistradas(
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestParam(required = false) String semestre) {
        return ResponseEntity.ok(professorService.listarMinhasDisciplinas(principal.getId(), semestre));
    }

    @GetMapping("/disciplinas/{disciplinaId}/alunos")
    public ResponseEntity<MatriculaDtos.ProfessorTurmaDetalheResponse> diarioDeClasse(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable String disciplinaId) {
        return ResponseEntity.ok(professorService.consultarAlunosDaDisciplina(principal.getId(), disciplinaId));
    }
}
