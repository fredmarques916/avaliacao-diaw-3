package com.api.controller;

import com.api.dto.DisciplinaDtos;
import com.api.dto.MatriculaDtos;
import com.api.model.CobrancaNotificacao;
import com.api.security.CustomUserDetails;
import com.api.service.CobrancaService;
import com.api.service.MatriculaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/aluno")
public class AlunoController {

    private final MatriculaService matriculaService;
    private final CobrancaService cobrancaService;

    public AlunoController(MatriculaService matriculaService, CobrancaService cobrancaService) {
        this.matriculaService = matriculaService;
        this.cobrancaService = cobrancaService;
    }

    @GetMapping("/resumo")
    public ResponseEntity<MatriculaDtos.ResumoAlunoResponse> resumoSemestral(
            @AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(matriculaService.obterResumoAluno(principal.getId()));
    }

    @GetMapping("/disciplinas")
    public ResponseEntity<List<DisciplinaDtos.DisciplinaResponse>> ofertaSemestre(
            @AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(matriculaService.listarDisciplinasSemestreParaAluno(principal.getId()));
    }

    @PostMapping("/matriculas")
    public ResponseEntity<MatriculaDtos.MatriculaDetalheResponse> inscrever(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody MatriculaDtos.RealizarMatriculaRequest payload) {
        MatriculaDtos.MatriculaDetalheResponse criada =
                matriculaService.realizarMatricula(principal.getId(), payload.disciplinaId());
        return ResponseEntity.status(HttpStatus.CREATED).body(criada);
    }

    @DeleteMapping("/matriculas/{matriculaId}")
    public ResponseEntity<Map<String, String>> desistir(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable String matriculaId) {
        matriculaService.cancelarMatricula(principal.getId(), matriculaId);
        return ResponseEntity.ok(Map.of("message", "Matrícula cancelada e sistema de cobranças notificado."));
    }

    @GetMapping("/cobrancas")
    public ResponseEntity<List<CobrancaNotificacao>> historicoCobrancas(
            @AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(cobrancaService.listarPorAluno(principal.getId()));
    }
}
