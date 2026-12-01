package com.example.controller;

import com.example.dao.ConfiguracaoDao;
import com.example.exception.ApiException;
import com.example.model.Configuracao;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * /api/configuracao (Atividade 8): regras de pontuação do campeonato.
 *   GET  (sem parâmetro)        lista todas as regras (logado)
 *   GET  ?chave=PONTOS_VITORIA  mostra uma regra (logado)
 *   PUT  ?chave=PONTOS_VITORIA  {"valor": "2"}  altera (organizador)
 */
public class ConfiguracaoController extends BaseController {

    private static final long serialVersionUID = 1L;

    private final transient ConfiguracaoDao configuracaoDao = new ConfiguracaoDao();

    /** Corpo JSON aceito: {"valor": "2"} (o número também pode vir sem aspas). */
    public static class Entrada {
        String valor;
    }

    @Override
    protected void get(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        String chave = chaveDaUrl(req);
        if (chave == null) {
            enviar(resp, configuracaoDao.listar());
        } else {
            enviar(resp, obterOuFalhar(chave));
        }
    }

    @Override
    protected void put(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        String chave = chaveDaUrl(req);
        if (chave == null) {
            throw ApiException.requisicaoInvalida("chave e obrigatoria");
        }
        Configuracao configuracao = obterOuFalhar(chave);
        Entrada e = lerCorpo(req, Entrada.class);

        String texto = (e.valor == null) ? "" : e.valor.trim();
        int numero;
        try {
            numero = Integer.parseInt(texto);
        } catch (NumberFormatException ex) {
            throw ApiException.requisicaoInvalida("valor deve ser um numero inteiro");
        }
        if (numero < 0) {
            throw ApiException.requisicaoInvalida("valor nao pode ser negativo");
        }
        if (Configuracao.PERMITE_EMPATE.equals(configuracao.getChave()) && numero != 0 && numero != 1) {
            throw ApiException.requisicaoInvalida("PERMITE_EMPATE deve ser 0 ou 1");
        }

        configuracao.setValor(String.valueOf(numero));
        configuracaoDao.atualizar(configuracao);
        enviar(resp, configuracaoDao.buscarPorId(chave));
    }

    /** Lê ?chave= (sempre em maiúsculas). Devolve null se não veio. */
    private String chaveDaUrl(HttpServletRequest req) {
        String chave = req.getParameter("chave");
        if (chave == null || chave.trim().isEmpty()) {
            return null;
        }
        return chave.trim().toUpperCase(Locale.ROOT);
    }

    private Configuracao obterOuFalhar(String chave) throws SQLException {
        Configuracao configuracao = configuracaoDao.buscarPorId(chave);
        if (configuracao == null) {
            throw ApiException.naoEncontrado("Configuracao nao encontrada");
        }
        return configuracao;
    }
}
