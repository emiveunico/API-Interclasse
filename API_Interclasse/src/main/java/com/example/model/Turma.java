package com.example.model;

/** Tabela "turma". Ex.: nome "2º DS", curso "Desenvolvimento de Sistemas", ano 2. */
public class Turma {

    private int id;
    private String nome;
    private String curso;
    private int ano;

    public Turma() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getCurso() { return curso; }
    public void setCurso(String curso) { this.curso = curso; }

    public int getAno() { return ano; }
    public void setAno(int ano) { this.ano = ano; }
}
