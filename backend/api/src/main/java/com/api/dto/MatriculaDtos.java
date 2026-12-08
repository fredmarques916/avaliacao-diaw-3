package com.api.dto;

import com.api.model.enums.StatusDisciplina;
import com.api.model.enums.StatusMatricula;
import com.api.model.enums.StatusPeriodoMatricula;
import com.api.model.enums.TipoDisciplina;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class MatriculaDtos {

    private MatriculaDtos() {
    }

    public record RealizarMatriculaRequest(
            @NotBlank(message = "Disciplina é obrigatória.") String disciplinaId
    ) {
    }

    public record MatriculaDetalheResponse(
            String id,
            String disciplinaId,
            String codigoDisciplina,
            String nomeDisciplina,
            String cursoNome,
            String professorNome,
            String semestre,
            TipoDisciplina tipoDisciplina,
            StatusDisciplina statusDisciplina,
            StatusMatricula statusMatricula,
            BigDecimal valor,
            LocalDateTime dataMatricula,
            LocalDateTime dataCancelamento
    ) {
    }

    public record ResumoAlunoResponse(
            String semestreAtual,
            boolean periodoMatriculasAberto,
            StatusPeriodoMatricula statusPeriodo,
            long obrigatoriasMatriculadas,
            int limiteObrigatorias,
            long optativasMatriculadas,
            int limiteOptativas,
            BigDecimal valorTotalSemestre,
            List<MatriculaDetalheResponse> matriculasAtivas,
            List<MatriculaDetalheResponse> historicoMatriculas
    ) {
    }

    public record AlunoMatriculadoResponse(
            String matriculaId,
            String alunoId,
            String nome,
            String email,
            String registroAcademico,
            String cursoNome,
            StatusMatricula statusMatricula,
            LocalDateTime dataMatricula
    ) {
    }

    public record ProfessorTurmaDetalheResponse(
            DisciplinaDtos.DisciplinaResponse disciplina,
            List<AlunoMatriculadoResponse> alunos
    ) {
    }

    public record SecretariaDashboardResponse(
            long totalCursos,
            long totalDisciplinas,
            long totalProfessores,
            long totalAlunos,
            long totalMatriculasAtivas,
            long totalNotificacoesCobranca,
            CurriculoDtos.CurriculoResponse curriculoAtivo
    ) {
    }
}
