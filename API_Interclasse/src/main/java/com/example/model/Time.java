package com.example.model;

/** Tabela "time". Uma equipe do interclasse. */
public class Time {

    private int id;
    private String nome;
    private String cor;
    private String responsavel;
    private String contato;
    private String criadoEm;

    public Time() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getCor() { return cor; }
    public void setCor(String cor) { this.cor = cor; }

    public String getResponsavel() { return responsavel; }
    public void setResponsavel(String responsavel) { this.responsavel = responsavel; }

    public String getContato() { return contato; }
    public void setContato(String contato) { this.contato = contato; }

    public String getCriadoEm() { return criadoEm; }
    public void setCriadoEm(String criadoEm) { this.criadoEm = criadoEm; }
}
