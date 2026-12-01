package com.example.model;

/** Tabela "usuario". Quem faz login na API. */
public class Usuario {

    public static final String PARTICIPANTE = "PARTICIPANTE";
    public static final String ORGANIZADOR = "ORGANIZADOR";

    private int id;
    private String nome;
    private String email;
    // transient = o Gson IGNORA este campo, então o hash da senha nunca aparece nas respostas JSON.
    private transient String senha;
    private String tipo;
    private String criadoEm;

    public Usuario() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getCriadoEm() { return criadoEm; }
    public void setCriadoEm(String criadoEm) { this.criadoEm = criadoEm; }
}
