package com.api.model;

import com.api.model.enums.StatusCobranca;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "notificacoes_cobranca")
public class CobrancaNotificacao {

    @Id
    private String id;

    private String alunoId;

    private String alunoNome;

    private String alunoEmail;

    private String semestre;

    private String tipoEvento;

    private List<ItemCobranca> disciplinas = new ArrayList<>();

    private BigDecimal valorTotal = BigDecimal.ZERO;

    private StatusCobranca statusCobranca = StatusCobranca.ENVIADA;

    private String mensagem;

    private LocalDateTime dataHora = LocalDateTime.now();

    public CobrancaNotificacao() {
    }

    public CobrancaNotificacao(String alunoId, String alunoNome, String alunoEmail, String semestre,
                               String tipoEvento, List<ItemCobranca> disciplinas,
                               StatusCobranca statusCobranca, String mensagem) {
        this.alunoId = alunoId;
        this.alunoNome = alunoNome;
        this.alunoEmail = alunoEmail;
        this.semestre = semestre;
        this.tipoEvento = tipoEvento;
        this.disciplinas = disciplinas != null ? new ArrayList<>(disciplinas) : new ArrayList<>();
        this.statusCobranca = statusCobranca;
        this.mensagem = mensagem;
        this.dataHora = LocalDateTime.now();
        recalcularValorTotal();
    }

    public void recalcularValorTotal() {
        this.valorTotal = this.disciplinas.stream()
                .map(item -> item.getValor() != null ? item.getValor() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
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

    public String getAlunoNome() {
        return alunoNome;
    }

    public void setAlunoNome(String alunoNome) {
        this.alunoNome = alunoNome;
    }

    public String getAlunoEmail() {
        return alunoEmail;
    }

    public void setAlunoEmail(String alunoEmail) {
        this.alunoEmail = alunoEmail;
    }

    public String getSemestre() {
        return semestre;
    }

    public void setSemestre(String semestre) {
        this.semestre = semestre;
    }

    public String getTipoEvento() {
        return tipoEvento;
    }

    public void setTipoEvento(String tipoEvento) {
        this.tipoEvento = tipoEvento;
    }

    public List<ItemCobranca> getDisciplinas() {
        return disciplinas;
    }

    public void setDisciplinas(List<ItemCobranca> disciplinas) {
        this.disciplinas = disciplinas != null ? new ArrayList<>(disciplinas) : new ArrayList<>();
        recalcularValorTotal();
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }

    public StatusCobranca getStatusCobranca() {
        return statusCobranca;
    }

    public void setStatusCobranca(StatusCobranca statusCobranca) {
        this.statusCobranca = statusCobranca;
    }

    public String getMensagem() {
        return mensagem;
    }

    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }
}
