package com.api.dto;

import com.api.model.enums.StatusDisciplina;
import com.api.model.enums.StatusPeriodoMatricula;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class CurriculoDtos {

    private CurriculoDtos() {
    }

    public record CurriculoRequest(
            @NotBlank(message = "Identificador do semestre é obrigatório (ex: 2026/2).") String semestre,
            String descricao,
            LocalDate dataInicioMatriculas,
            LocalDate dataFimMatriculas,
            Boolean ativo,
            List<String> disciplinasIds
    ) {
    }

    public record CurriculoResponse(
            String id,
            String semestre,
            String descricao,
            boolean ativo,
            boolean periodoMatriculasAberto,
            StatusPeriodoMatricula statusPeriodo,
            LocalDate dataInicioMatriculas,
            LocalDate dataFimMatriculas,
            LocalDateTime encerradoEm,
            List<String> disciplinasIds,
            List<DisciplinaDtos.DisciplinaResponse> disciplinas
    ) {
    }

    public record ResultadoDisciplinaEncerramento(
            String disciplinaId,
            String codigo,
            String nome,
            long totalInscritos,
            StatusDisciplina statusAnterior,
            StatusDisciplina statusFinal
    ) {
    }

    public record EncerramentoPeriodoResponse(
            String curriculoId,
            String semestre,
            StatusPeriodoMatricula statusPeriodo,
            LocalDateTime encerradoEm,
            int totalDisciplinasAvaliadas,
            int totalAtivas,
            int totalCanceladas,
            List<ResultadoDisciplinaEncerramento> resultados
    ) {
    }
}
