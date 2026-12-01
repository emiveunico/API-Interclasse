package com.example.model;

import java.text.Collator;
import java.util.Locale;

/**
 * Uma linha da tabela de classificação (um time). Implementa Comparable: assim
 * Collections.sort(lista) ordena sozinho seguindo a seção 5.4 do README.
 */
public class LinhaClassificacao implements Comparable<LinhaClassificacao> {

    // Compara nomes em ordem alfabética do português, ignorando maiúsculas e acentos.
    private static final Collator ALFABETO = criarAlfabeto();

    private int posicao;
    private final int timeId;
    private final String timeNome;
    private int jogos;
    private int vitorias;
    private int empates;
    private int derrotas;
    private int golsPro;
    private int golsContra;
    private int saldoGols;
    private int pontos;

    public LinhaClassificacao(int timeId, String timeNome) {
        this.timeId = timeId;
        this.timeNome = timeNome;
    }

    private static Collator criarAlfabeto() {
        Collator coletor = Collator.getInstance(Locale.forLanguageTag("pt-BR"));
        coletor.setStrength(Collator.PRIMARY);
        return coletor;
    }

    /** Soma um jogo finalizado ao desempenho do time. */
    public void registrarJogo(int marcados, int sofridos, RegrasPontuacao regras) {
        jogos++;
        golsPro += marcados;
        golsContra += sofridos;
        saldoGols = golsPro - golsContra;
        if (marcados > sofridos) {
            vitorias++;
            pontos += regras.getPontosVitoria();
        } else if (marcados == sofridos) {
            empates++;
            pontos += regras.getPontosEmpate();
        } else {
            derrotas++;
            pontos += regras.getPontosDerrota();
        }
    }

    /**
     * Critérios da seção 5.4: mais pontos, depois mais vitórias, depois melhor saldo de gols,
     * depois nome em ordem alfabética (e o id só para o resultado ser sempre o mesmo).
     * Resultado negativo = "este time vem ANTES do outro".
     */
    @Override
    public int compareTo(LinhaClassificacao outra) {
        if (pontos != outra.pontos) {
            return Integer.compare(outra.pontos, pontos);
        }
        if (vitorias != outra.vitorias) {
            return Integer.compare(outra.vitorias, vitorias);
        }
        if (saldoGols != outra.saldoGols) {
            return Integer.compare(outra.saldoGols, saldoGols);
        }
        int porNome = ALFABETO.compare(timeNome, outra.timeNome);
        if (porNome != 0) {
            return porNome;
        }
        return Integer.compare(timeId, outra.timeId);
    }

    public int getPosicao() { return posicao; }
    public void setPosicao(int posicao) { this.posicao = posicao; }
    public int getTimeId() { return timeId; }
    public String getTimeNome() { return timeNome; }
    public int getJogos() { return jogos; }
    public int getVitorias() { return vitorias; }
    public int getEmpates() { return empates; }
    public int getDerrotas() { return derrotas; }
    public int getGolsPro() { return golsPro; }
    public int getGolsContra() { return golsContra; }
    public int getSaldoGols() { return saldoGols; }
    public int getPontos() { return pontos; }
}
