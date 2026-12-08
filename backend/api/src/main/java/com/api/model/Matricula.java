package com.api.model;

import com.api.model.enums.StatusMatricula;
import com.api.model.enums.TipoDisciplina;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "matriculas")
@CompoundIndex(name = "aluno_disciplina_semestre_idx", def = "{'alunoId': 1, 'disciplinaId': 1, 'semestre': 1}")
public class Matricula {

    public static final int MAX_OBRIGATORIAS_SEMESTRE = 4;
    public static final int MAX_OPTATIVAS_SEMESTRE = 2;

    @Id
    private String id;

    private String alunoId;

    private String disciplinaId;

    private String semestre;

    private TipoDisciplina tipoDisciplina;

    private StatusMatricula status = StatusMatricula.ATIVA;

    private LocalDateTime dataMatricula = LocalDateTime.now();

    private LocalDateTime dataCancelamento;

    public Matricula() {
    }

    public Matricula(String alunoId, String disciplinaId, String semestre, TipoDisciplina tipoDisciplina) {
        this.alunoId = alunoId;
        this.disciplinaId = disciplinaId;
        this.semestre = semestre;
        this.tipoDisciplina = tipoDisciplina;
        this.status = StatusMatricula.ATIVA;
        this.dataMatricula = LocalDateTime.now();
    }

    public void cancelar() {
        this.status = StatusMatricula.CANCELADA;
        this.dataCancelamento = LocalDateTime.now();
    }

    public void cancelarPorTurma() {
        this.status = StatusMatricula.CANCELADA_TURMA;
        this.dataCancelamento = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getAlunoId() {
        return alunoId;
    }

    public void setAlunoId(String alunoId) {
        this.alunoId = alunoId;
    }

    public String getDisciplinaId() {
        return disciplinaId;
    }

    public void setDisciplinaId(String disciplinaId) {
        this.disciplinaId = disciplinaId;
    }

    public String getSemestre() {
        return semestre;
    }

    public void setSemestre(String semestre) {
        this.semestre = semestre;
    }

    public TipoDisciplina getTipoDisciplina() {
        return tipoDisciplina;
    }

    public void setTipoDisciplina(TipoDisciplina tipoDisciplina) {
        this.tipoDisciplina = tipoDisciplina;
    }

    public StatusMatricula getStatus() {
        return status;
    }

    public void setStatus(StatusMatricula status) {
        this.status = status;
    }

    public LocalDateTime getDataMatricula() {
        return dataMatricula;
    }

    public void setDataMatricula(LocalDateTime dataMatricula) {
        this.dataMatricula = dataMatricula;
    }

    public LocalDateTime getDataCancelamento() {
        return dataCancelamento;
    }

    public void setDataCancelamento(LocalDateTime dataCancelamento) {
        this.dataCancelamento = dataCancelamento;
    }
}
