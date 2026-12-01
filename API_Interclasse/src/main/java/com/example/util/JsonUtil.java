package com.example.util;

import com.example.exception.ApiException;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** Converte objetos Java <-> JSON (usando Gson) e escreve as respostas HTTP. */
public final class JsonUtil {

    // serializeNulls: campos vazios saem como null, então o JSON sempre tem o mesmo formato.
    private static final Gson GSON = new GsonBuilder().serializeNulls().create();

    private JsonUtil() {
    }

    /** Lê o corpo da requisição (JSON) e transforma em um objeto da classe "tipo". */
    public static <T> T lerCorpo(HttpServletRequest req, Class<T> tipo) throws IOException {
        StringBuilder texto = new StringBuilder();
        try (BufferedReader leitor = req.getReader()) {
            char[] buffer = new char[1024];
            int lidos;
            while ((lidos = leitor.read(buffer)) != -1) {
                texto.append(buffer, 0, lidos);
            }
        }
        String json = texto.toString().trim();
        if (json.isEmpty()) {
            throw ApiException.requisicaoInvalida(
                    "corpo da requisicao vazio (envie um JSON com Content-Type: application/json)");
        }
        try {
            T objeto = GSON.fromJson(json, tipo);
            if (objeto == null) {
                throw ApiException.requisicaoInvalida("corpo da requisicao invalido");
            }
            return objeto;
        } catch (JsonParseException e) {
            throw ApiException.requisicaoInvalida("json invalido");
        }
    }

    /** Escreve "corpo" como JSON na resposta, com o status HTTP informado. */
    public static void enviar(HttpServletResponse resp, int status, Object corpo) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        PrintWriter saida = resp.getWriter();
        saida.write(GSON.toJson(corpo));
        saida.flush();
    }

    /** Resposta de erro padrão da API: {"erro": "mensagem"}. */
    public static void enviarErro(HttpServletResponse resp, int status, String mensagem) throws IOException {
        Map<String, String> erro = new LinkedHashMap<>();
        erro.put("erro", mensagem);
        enviar(resp, status, erro);
    }
}
