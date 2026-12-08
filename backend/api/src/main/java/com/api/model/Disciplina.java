package com.api.model;

import com.api.model.enums.StatusDisciplina;
import com.api.model.enums.TipoDisciplina;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

@Document(collection = "disciplinas")
@CompoundIndex(name = "codigo_semestre_idx", def = "{'codigo': 1, 'semestre': 1}", unique = true)
public class Disciplina {

    public static final int LIMITE_MAXIMO_ALUNOS = 60;
    public static final int MINIMO_ALUNOS_ATIVACAO = 3;

    @Id
    private String id;

    private String codigo;

    private String nome;

    private String cursoId;

    private String professorId;

    private String semestre;

    private TipoDisciplina tipo;

    private StatusDisciplina status = StatusDisciplina.ABERTA;

    private int creditos = 4;

    private BigDecimal valor = new BigDecimal("350.00");

    private int capacidadeMaxima = LIMITE_MAXIMO_ALUNOS;

    public Disciplina() {
    }

    public Disciplina(String codigo, String nome, String cursoId, String professorId,
                      String semestre, TipoDisciplina tipo, int creditos, BigDecimal valor) {
        this.codigo = codigo;
        this.nome = nome;
        this.cursoId = cursoId;
        this.professorId = professorId;
        this.semestre = semestre;
        this.tipo = tipo;
        this.status = StatusDisciplina.ABERTA;
        this.creditos = creditos;
        this.valor = valor != null ? valor : new BigDecimal("350.00");
        this.capacidadeMaxima = LIMITE_MAXIMO_ALUNOS;
    }

    public boolean aceitaMatricula(long totalInscritos) {
        return (this.status == StatusDisciplina.ABERTA || this.status == StatusDisciplina.ATIVA)
                && totalInscritos < this.capacidadeMaxima;
    }

    public void atualizarStatusPorLotacao(long totalInscritos, boolean periodoAberto) {
        if (this.status == StatusDisciplina.CANCELADA) {
            return;
        }
        if (totalInscritos >= this.capacidadeMaxima) {
            this.status = StatusDisciplina.ENCERRADA;
        } else if (periodoAberto && this.status == StatusDisciplina.ENCERRADA) {
            this.status = StatusDisciplina.ABERTA;
        }
    }

    public StatusDisciplina avaliarEncerramentoPeriodo(long totalInscritos) {
        if (totalInscritos < MINIMO_ALUNOS_ATIVACAO) {
            this.status = StatusDisciplina.CANCELADA;
        } else {
            this.status = StatusDisciplina.ATIVA;
        }
        return this.status;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCursoId() {
        return cursoId;
    }

    public void setCursoId(String cursoId) {
        this.cursoId = cursoId;
    }

    public String getProfessorId() {
        return professorId;
    }

    public void setProfessorId(String professorId) {
        this.professorId = professorId;
    }

    public String getSemestre() {
        return semestre;
    }

    public void setSemestre(String semestre) {
        this.semestre = semestre;
    }

    public TipoDisciplina getTipo() {
        return tipo;
    }

    public void setTipo(TipoDisciplina tipo) {
        this.tipo = tipo;
    }

    public StatusDisciplina getStatus() {
        return status;
    }

    public void setStatus(StatusDisciplina status) {
        this.status = status;
    }

    public int getCreditos() {
        return creditos;
    }

    public void setCreditos(int creditos) {
        this.creditos = creditos;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public int getCapacidadeMaxima() {
        return capacidadeMaxima;
    }

    public void setCapacidadeMaxima(int capacidadeMaxima) {
        this.capacidadeMaxima = Math.min(Math.max(capacidadeMaxima, 1), LIMITE_MAXIMO_ALUNOS);
    }
}
