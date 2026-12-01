package com.example.model;

/** Tabela "modalidade". Ex.: FUTSAL, VOLEI, QUEIMADA. "ativo" vale 1 (ativa) ou 0 (desativada). */
public class Modalidade {

    private int id;
    private String nome;
    private int ativo;

    public Modalidade() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public int getAtivo() { return ativo; }
    public void setAtivo(int ativo) { this.ativo = ativo; }
}
