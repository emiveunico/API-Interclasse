package com.example.util;

import com.example.model.LinhaClassificacao;
import java.util.List;

/** Gera o CSV da classificação (Bônus 17). Separador ";" para abrir direto no Excel em português. */
public final class CsvUtil {

    private static final String SEPARADOR = ";";
    private static final String QUEBRA = "\r\n";

    private CsvUtil() {
    }

    public static String classificacao(List<LinhaClassificacao> tabela) {
        StringBuilder csv = new StringBuilder();
        csv.append('\uFEFF');   // BOM: faz o Excel reconhecer UTF-8 (acentos corretos)
        csv.append("posicao;time;jogos;vitorias;empates;derrotas;gols_pro;gols_contra;saldo_gols;pontos")
                .append(QUEBRA);
        for (LinhaClassificacao linha : tabela) {
            csv.append(linha.getPosicao()).append(SEPARADOR)
                    .append(campo(linha.getTimeNome())).append(SEPARADOR)
                    .append(linha.getJogos()).append(SEPARADOR)
                    .append(linha.getVitorias()).append(SEPARADOR)
                    .append(linha.getEmpates()).append(SEPARADOR)
                    .append(linha.getDerrotas()).append(SEPARADOR)
                    .append(linha.getGolsPro()).append(SEPARADOR)
                    .append(linha.getGolsContra()).append(SEPARADOR)
                    .append(linha.getSaldoGols()).append(SEPARADOR)
                    .append(linha.getPontos())
                    .append(QUEBRA);
        }
        return csv.toString();
    }

    /** Protege um texto para virar uma célula de CSV. */
    static String campo(String texto) {
        if (texto == null) {
            return "";
        }
        String valor = texto;
        // Textos que começam com = + - @ seriam lidos como FÓRMULA pelo Excel: neutraliza com um apóstrofo.
        if (!valor.isEmpty() && "=+-@".indexOf(valor.charAt(0)) >= 0) {
            valor = "'" + valor;
        }
        if (valor.contains(SEPARADOR) || valor.contains("\"") || valor.contains("\n") || valor.contains("\r")) {
            valor = "\"" + valor.replace("\"", "\"\"") + "\"";
        }
        return valor;
    }
}
