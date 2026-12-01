package com.example.model;

/** Tabela "configuracao". Pares chave/valor com as regras de pontuação (mudam sem mexer no código). */
public class Configuracao {

    public static final String PONTOS_VITORIA = "PONTOS_VITORIA";
    public static final String PONTOS_EMPATE = "PONTOS_EMPATE";
    public static final String PONTOS_DERROTA = "PONTOS_DERROTA";
    public static final String PERMITE_EMPATE = "PERMITE_EMPATE";

    private String chave;
    private String valor;

    public Configuracao() {
    }

    public Configuracao(String chave, String valor) {
        this.chave = chave;
        this.valor = valor;
    }

    public String getChave() { return chave; }
    public void setChave(String chave) { this.chave = chave; }

    public String getValor() { return valor; }
    public void setValor(String valor) { this.valor = valor; }
}
