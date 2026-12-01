package com.example.util;

import javax.servlet.http.HttpServletRequest;

/** Pequenas funções para ler a URL da requisição. */
public final class RotaUtil {

    private RotaUtil() {
    }

    /**
     * Caminho da requisição sem o contexto "/api" e sem a barra final.
     * Ex.: /api/times/ -> "/times"; /api/auth/login -> "/auth/login"; /api -> "/".
     */
    public static String caminho(HttpServletRequest req) {
        String uri = req.getRequestURI();
        String contexto = req.getContextPath();
        String caminho = uri.startsWith(contexto) ? uri.substring(contexto.length()) : uri;
        int pontoEVirgula = caminho.indexOf(';');   // remove ";jsessionid=..." se existir
        if (pontoEVirgula >= 0) {
            caminho = caminho.substring(0, pontoEVirgula);
        }
        while (caminho.length() > 1 && caminho.endsWith("/")) {
            caminho = caminho.substring(0, caminho.length() - 1);
        }
        return caminho.isEmpty() ? "/" : caminho;
    }

    /**
     * Aceita "?id=1&acao=finalizar" e também o formato escrito no README, "?id=1/finalizar".
     * Devolve um vetor {id, acao}; qualquer um dos dois pode ser null.
     */
    public static String[] separarIdEAcao(String idBruto, String acaoParametro) {
        String id = (idBruto == null) ? null : idBruto.trim();
        String acao = (acaoParametro == null) ? null : acaoParametro.trim();
        if (id != null) {
            int barra = id.indexOf('/');
            if (barra >= 0) {
                String resto = id.substring(barra + 1).replace("/", "").trim();
                id = id.substring(0, barra).trim();
                if (!resto.isEmpty()) {
                    acao = resto;
                }
            }
        }
        if (acao != null && acao.isEmpty()) {
            acao = null;
        }
        return new String[] {id, acao};
    }
}
