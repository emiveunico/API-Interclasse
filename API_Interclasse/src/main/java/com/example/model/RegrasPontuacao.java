package com.example.model;

/**
 * Objeto de valor (imutável) com as regras de pontuação já convertidas para números.
 * Não é uma tabela: é montado pelo ConfiguracaoDao a partir da tabela "configuracao".
 */
public class RegrasPontuacao {

    private final int pontosVitoria;
    private final int pontosEmpate;
    private final int pontosDerrota;
    private final boolean permiteEmpate;

    public RegrasPontuacao(int pontosVitoria, int pontosEmpate, int pontosDerrota, boolean permiteEmpate) {
        this.pontosVitoria = pontosVitoria;
        this.pontosEmpate = pontosEmpate;
        this.pontosDerrota = pontosDerrota;
        this.permiteEmpate = permiteEmpate;
    }

    /** Valores padrão do README: 3 / 1 / 0 e empate permitido. */
    public static RegrasPontuacao padrao() {
        return new RegrasPontuacao(3, 1, 0, true);
    }

    public int getPontosVitoria() { return pontosVitoria; }
    public int getPontosEmpate() { return pontosEmpate; }
    public int getPontosDerrota() { return pontosDerrota; }
    public boolean isPermiteEmpate() { return permiteEmpate; }
}
