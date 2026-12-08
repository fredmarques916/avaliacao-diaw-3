package com.api.model;

import com.api.model.enums.TipoDisciplina;

import java.math.BigDecimal;

public class ItemCobranca {

    private String disciplinaId;
    private String codigoDisciplina;
    private String nomeDisciplina;
    private TipoDisciplina tipo;
    private BigDecimal valor;

    public ItemCobranca() {
    }

    public ItemCobranca(String disciplinaId, String codigoDisciplina, String nomeDisciplina,
                        TipoDisciplina tipo, BigDecimal valor) {
        this.disciplinaId = disciplinaId;
        this.codigoDisciplina = codigoDisciplina;
        this.nomeDisciplina = nomeDisciplina;
        this.tipo = tipo;
        this.valor = valor != null ? valor : BigDecimal.ZERO;
    }

    public String getDisciplinaId() {
        return disciplinaId;
    }

    public void setDisciplinaId(String disciplinaId) {
        this.disciplinaId = disciplinaId;
    }

    public String getCodigoDisciplina() {
        return codigoDisciplina;
    }

    public void setCodigoDisciplina(String codigoDisciplina) {
        this.codigoDisciplina = codigoDisciplina;
    }

    public String getNomeDisciplina() {
        return nomeDisciplina;
    }

    public void setNomeDisciplina(String nomeDisciplina) {
        this.nomeDisciplina = nomeDisciplina;
    }

    public TipoDisciplina getTipo() {
        return tipo;
    }

    public void setTipo(TipoDisciplina tipo) {
        this.tipo = tipo;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }
}
