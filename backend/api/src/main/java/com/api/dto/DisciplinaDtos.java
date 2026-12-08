package com.api.dto;

import com.api.model.enums.StatusDisciplina;
import com.api.model.enums.TipoDisciplina;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public final class DisciplinaDtos {

    private DisciplinaDtos() {
    }

    public record DisciplinaRequest(
            @NotBlank(message = "Código da disciplina é obrigatório.") String codigo,
            @NotBlank(message = "Nome da disciplina é obrigatório.") String nome,
            @NotBlank(message = "Curso é obrigatório.") String cursoId,
            @NotBlank(message = "Professor responsável é obrigatório.") String professorId,
            @NotBlank(message = "Semestre é obrigatório.") String semestre,
            @NotNull(message = "Tipo da disciplina é obrigatório.") TipoDisciplina tipo,
            StatusDisciplina status,
            @Min(value = 1, message = "Créditos devem ser no mínimo 1.") int creditos,
            @DecimalMin(value = "0.0", message = "Valor não pode ser negativo.") BigDecimal valor,
            @Min(value = 3, message = "Capacidade mínima é 3 alunos.")
            @Max(value = 60, message = "Capacidade máxima é 60 alunos.") Integer capacidadeMaxima
    ) {
    }

    public record DisciplinaResponse(
            String id,
            String codigo,
            String nome,
            String cursoId,
            String cursoNome,
            String professorId,
            String professorNome,
            String semestre,
            TipoDisciplina tipo,
            StatusDisciplina status,
            int creditos,
            BigDecimal valor,
            int capacidadeMaxima,
            long quantidadeInscritos,
            long vagasRestantes,
            boolean matriculado
    ) {
    }
}
