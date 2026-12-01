package com.example.service;

import com.example.model.LinhaClassificacao;
import com.example.model.Partida;
import com.example.model.RegrasPontuacao;
import com.example.model.Time;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Regra de negócio da classificação (Atividade 9). Não conhece HTTP nem SQL:
 * recebe listas prontas e devolve a tabela ordenada. Por isso é fácil de testar.
 */
public class ClassificacaoService {

    /**
     * @param times    times que aparecem na tabela (inscrição CONFIRMADA na modalidade)
     * @param partidas partidas da modalidade (só as FINALIZADAS contam)
     * @param regras   pontos por vitória/empate/derrota
     */
    public List<LinhaClassificacao> calcular(List<Time> times, List<Partida> partidas, RegrasPontuacao regras) {
        Map<Integer, LinhaClassificacao> linhas = new LinkedHashMap<>();
        for (Time time : times) {
            linhas.put(time.getId(), new LinhaClassificacao(time.getId(), time.getNome()));
        }

        for (Partida partida : partidas) {
            if (!Partida.FINALIZADA.equals(partida.getStatus())) {
                continue;
            }
            LinhaClassificacao a = linhaDoTime(linhas, partida.getTimeAId(), partida.getTimeANome());
            LinhaClassificacao b = linhaDoTime(linhas, partida.getTimeBId(), partida.getTimeBNome());
            a.registrarJogo(partida.getPlacarA(), partida.getPlacarB(), regras);
            b.registrarJogo(partida.getPlacarB(), partida.getPlacarA(), regras);
        }

        List<LinhaClassificacao> tabela = new ArrayList<>(linhas.values());
        Collections.sort(tabela);   // usa o compareTo da LinhaClassificacao
        for (int i = 0; i < tabela.size(); i++) {
            tabela.get(i).setPosicao(i + 1);
        }
        return tabela;
    }

    private LinhaClassificacao linhaDoTime(Map<Integer, LinhaClassificacao> linhas, int timeId, String nome) {
        LinhaClassificacao linha = linhas.get(timeId);
        if (linha == null) {
            linha = new LinhaClassificacao(timeId, nome != null ? nome : "time " + timeId);
            linhas.put(timeId, linha);
        }
        return linha;
    }
}
