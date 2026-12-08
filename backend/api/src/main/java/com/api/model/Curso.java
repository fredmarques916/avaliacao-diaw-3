package com.api.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Document(collection = "cursos")
public class Curso {

    @Id
    private String id;

    @Indexed(unique = true)
    private String codigo;

    private String nome;

    private int numeroCreditos;

    private List<String> disciplinasIds = new ArrayList<>();

    public Curso() {
    }

    public Curso(String codigo, String nome, int numeroCreditos) {
        this.codigo = codigo;
        this.nome = nome;
        this.numeroCreditos = numeroCreditos;
        this.disciplinasIds = new ArrayList<>();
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

    public int getNumeroCreditos() {
        return numeroCreditos;
    }

    public void setNumeroCreditos(int numeroCreditos) {
        this.numeroCreditos = numeroCreditos;
    }

    public List<String> getDisciplinasIds() {
        return disciplinasIds;
    }

    public void setDisciplinasIds(List<String> disciplinasIds) {
        this.disciplinasIds = disciplinasIds != null ? new ArrayList<>(disciplinasIds) : new ArrayList<>();
    }
}
