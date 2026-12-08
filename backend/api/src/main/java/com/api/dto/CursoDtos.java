package com.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public final class CursoDtos {

    private CursoDtos() {
    }

    public record CursoRequest(
            @NotBlank(message = "Código do curso é obrigatório.") String codigo,
            @NotBlank(message = "Nome do curso é obrigatório.") String nome,
            @Min(value = 1, message = "Número de créditos deve ser positivo.") int numeroCreditos,
            List<String> disciplinasIds
    ) {
    }

    public record DisciplinaResumo(
            String id,
            String codigo,
            String nome,
            String semestre,
            String tipo,
            String status
    ) {
    }

    public record CursoResponse(
            String id,
            String codigo,
            String nome,
            int numeroCreditos,
            List<String> disciplinasIds,
            List<DisciplinaResumo> disciplinas
    ) {
    }
}
