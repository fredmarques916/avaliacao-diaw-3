package com.api.model;

import com.api.model.enums.StatusPeriodoMatricula;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "curriculos_semestre")
public class CurriculoSemestre {

    @Id
    private String id;

    @Indexed(unique = true)
    private String semestre;

    private String descricao;

    private boolean ativo = true;

    private boolean periodoMatriculasAberto = false;

    private StatusPeriodoMatricula statusPeriodo = StatusPeriodoMatricula.FECHADO;

    private LocalDate dataInicioMatriculas;

    private LocalDate dataFimMatriculas;

    private LocalDateTime encerradoEm;

    private List<String> disciplinasIds = new ArrayList<>();

    public CurriculoSemestre() {
    }

    public CurriculoSemestre(String semestre, String descricao, LocalDate dataInicioMatriculas, LocalDate dataFimMatriculas) {
        this.semestre = semestre;
        this.descricao = descricao;
        this.dataInicioMatriculas = dataInicioMatriculas;
        this.dataFimMatriculas = dataFimMatriculas;
        this.ativo = true;
        this.periodoMatriculasAberto = true;
        this.statusPeriodo = StatusPeriodoMatricula.ABERTO;
        this.disciplinasIds = new ArrayList<>();
    }

    public void abrirPeriodoMatriculas() {
        this.periodoMatriculasAberto = true;
        this.statusPeriodo = StatusPeriodoMatricula.ABERTO;
        this.encerradoEm = null;
    }

    public void fecharPeriodoMatriculas() {
        this.periodoMatriculasAberto = false;
        this.statusPeriodo = StatusPeriodoMatricula.FECHADO;
    }

    public void encerrarPeriodoMatriculas() {
        this.periodoMatriculasAberto = false;
        this.statusPeriodo = StatusPeriodoMatricula.ENCERRADO;
        this.encerradoEm = LocalDateTime.now();
    }

    public void adicionarDisciplina(String disciplinaId) {
        if (disciplinaId != null && !this.disciplinasIds.contains(disciplinaId)) {
            this.disciplinasIds.add(disciplinaId);
        }
    }

    public void removerDisciplina(String disciplinaId) {
        if (disciplinaId != null) {
            this.disciplinasIds.remove(disciplinaId);
        }
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSemestre() {
        return semestre;
    }

    public void setSemestre(String semestre) {
        this.semestre = semestre;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public boolean isPeriodoMatriculasAberto() {
        return periodoMatriculasAberto;
    }

    public void setPeriodoMatriculasAberto(boolean periodoMatriculasAberto) {
        this.periodoMatriculasAberto = periodoMatriculasAberto;
    }

    public StatusPeriodoMatricula getStatusPeriodo() {
        return statusPeriodo;
    }

    public void setStatusPeriodo(StatusPeriodoMatricula statusPeriodo) {
        this.statusPeriodo = statusPeriodo;
    }

    public LocalDate getDataInicioMatriculas() {
        return dataInicioMatriculas;
    }

    public void setDataInicioMatriculas(LocalDate dataInicioMatriculas) {
        this.dataInicioMatriculas = dataInicioMatriculas;
    }

    public LocalDate getDataFimMatriculas() {
        return dataFimMatriculas;
    }

    public void setDataFimMatriculas(LocalDate dataFimMatriculas) {
        this.dataFimMatriculas = dataFimMatriculas;
    }

    public LocalDateTime getEncerradoEm() {
        return encerradoEm;
    }

    public void setEncerradoEm(LocalDateTime encerradoEm) {
        this.encerradoEm = encerradoEm;
    }

    public List<String> getDisciplinasIds() {
        return disciplinasIds;
    }

    public void setDisciplinasIds(List<String> disciplinasIds) {
        this.disciplinasIds = disciplinasIds != null ? new ArrayList<>(disciplinasIds) : new ArrayList<>();
    }
}
