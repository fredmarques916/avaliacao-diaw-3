package com.api.controller;

import com.api.dto.CurriculoDtos;
import com.api.dto.MatriculaDtos;
import com.api.model.CobrancaNotificacao;
import com.api.model.enums.PerfilUsuario;
import com.api.model.enums.StatusMatricula;
import com.api.repository.*;
import com.api.service.CobrancaService;
import com.api.service.CurriculoSemestreService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/secretaria")
public class SecretariaCurriculoController {

    private final CurriculoSemestreService curriculos;
    private final CobrancaService cobrancas;
    private final CursoRepository cursoRepo;
    private final DisciplinaRepository disciplinaRepo;
    private final UsuarioRepository usuarioRepo;
    private final MatriculaRepository matriculaRepo;
    private final CobrancaNotificacaoRepository cobrancaRepo;

    public SecretariaCurriculoController(CurriculoSemestreService curriculos,
                                         CobrancaService cobrancas,
                                         CursoRepository cursoRepo,
                                         DisciplinaRepository disciplinaRepo,
                                         UsuarioRepository usuarioRepo,
                                         MatriculaRepository matriculaRepo,
                                         CobrancaNotificacaoRepository cobrancaRepo) {
        this.curriculos = curriculos;
        this.cobrancas = cobrancas;
        this.cursoRepo = cursoRepo;
        this.disciplinaRepo = disciplinaRepo;
        this.usuarioRepo = usuarioRepo;
        this.matriculaRepo = matriculaRepo;
        this.cobrancaRepo = cobrancaRepo;
    }

    @GetMapping("/dashboard")
    public MatriculaDtos.SecretariaDashboardResponse dashboard() {
        long ativos = matriculaRepo.findAll().stream()
                .filter(m -> m.getStatus() == StatusMatricula.ATIVA)
                .count();
        return new MatriculaDtos.SecretariaDashboardResponse(
                cursoRepo.count(),
                disciplinaRepo.count(),
                usuarioRepo.findByPerfilOrderByNomeAsc(PerfilUsuario.PROFESSOR).size(),
                usuarioRepo.findByPerfilOrderByNomeAsc(PerfilUsuario.ALUNO).size(),
                ativos,
                cobrancaRepo.count(),
                curriculos.obterAtivo()
        );
    }

    @GetMapping("/curriculos")
    public List<CurriculoDtos.CurriculoResponse> listarCurriculos() {
        return curriculos.listarTodos();
    }

    @PostMapping("/curriculos")
    public ResponseEntity<CurriculoDtos.CurriculoResponse> criarCurriculo(
            @Valid @RequestBody CurriculoDtos.CurriculoRequest body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(curriculos.criar(body));
    }

    @PutMapping("/curriculos/{id}")
    public CurriculoDtos.CurriculoResponse atualizarCurriculo(
            @PathVariable String id,
            @Valid @RequestBody CurriculoDtos.CurriculoRequest body) {
        return curriculos.atualizar(id, body);
    }

    @PostMapping("/curriculos/{id}/abrir-periodo")
    public CurriculoDtos.CurriculoResponse abrir(@PathVariable String id) {
        return curriculos.abrirPeriodo(id);
    }

    @PostMapping("/curriculos/{id}/fechar-periodo")
    public CurriculoDtos.CurriculoResponse fechar(@PathVariable String id) {
        return curriculos.fecharPeriodo(id);
    }

    @PostMapping("/curriculos/{id}/encerrar-periodo")
    public CurriculoDtos.EncerramentoPeriodoResponse encerrar(@PathVariable String id) {
        return curriculos.encerrarPeriodo(id);
    }

    @DeleteMapping("/curriculos/{id}")
    public Map<String, String> removerCurriculo(@PathVariable String id) {
        curriculos.excluir(id);
        return Map.of("message", "Currículo removido com sucesso.");
    }

    @GetMapping("/cobrancas")
    public List<CobrancaNotificacao> auditoriaCobrancas() {
        return cobrancas.listarTodas();
    }
}
