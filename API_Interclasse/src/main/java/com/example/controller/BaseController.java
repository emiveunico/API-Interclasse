package com.example.controller;

import com.example.exception.ApiException;
import com.example.util.JsonUtil;
import com.example.util.Validador;
import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Classe-mãe de TODOS os controllers (herança + padrão "Template Method").
 *
 * O container (Tomcat) chama service(); aqui decidimos qual método (get, post, put, patch, delete)
 * da classe-filha executar e tratamos os erros em um lugar só:
 *   - ApiException  -> {"erro": "..."} com o status da exceção (400, 404, 409...);
 *   - SQLException  -> 409 (duplicado / registro em uso), 503 (banco ocupado) ou 500;
 *   - qualquer outro erro inesperado -> 500.
 * Cada controller-filho SOBRESCREVE só os métodos HTTP que suporta; os outros respondem 405.
 */
public abstract class BaseController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    // ------------ métodos que as classes-filhas sobrescrevem (padrão: 405 método não permitido) ------------

    protected void get(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        throw ApiException.metodoNaoPermitido();
    }

    protected void post(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        throw ApiException.metodoNaoPermitido();
    }

    protected void put(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        throw ApiException.metodoNaoPermitido();
    }

    protected void patch(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        throw ApiException.metodoNaoPermitido();
    }

    protected void delete(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        throw ApiException.metodoNaoPermitido();
    }

    // ------------ ponto de entrada ------------

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");   // sem isto, acentos do corpo JSON chegam errados
        try {
            despachar(req, resp);
        } catch (ApiException e) {
            JsonUtil.enviarErro(resp, e.getStatus(), e.getMessage());
        } catch (SQLException e) {
            tratarErroDeBanco(resp, e);
        } catch (RuntimeException e) {
            log("erro inesperado em " + req.getRequestURI(), e);
            JsonUtil.enviarErro(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "erro interno do servidor");
        }
    }

    private void despachar(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        switch (req.getMethod()) {
            case "GET":
                get(req, resp);
                break;
            case "POST":
                post(req, resp);
                break;
            case "PUT":
                put(req, resp);
                break;
            case "PATCH":
                patch(req, resp);   // o HttpServlet padrão não conhece PATCH; por isso despachamos aqui
                break;
            case "DELETE":
                delete(req, resp);
                break;
            default:
                throw ApiException.metodoNaoPermitido();
        }
    }

    private void tratarErroDeBanco(HttpServletResponse resp, SQLException e) throws IOException {
        String texto = (e.getMessage() == null) ? "" : e.getMessage().toLowerCase(Locale.ROOT);
        if (texto.contains("unique constraint failed")) {
            JsonUtil.enviarErro(resp, HttpServletResponse.SC_CONFLICT,
                    "registro duplicado: ja existe um registro com esses dados");
        } else if (texto.contains("foreign key constraint failed")) {
            JsonUtil.enviarErro(resp, HttpServletResponse.SC_CONFLICT,
                    "operacao bloqueada: o registro esta ligado a outros dados");
        } else if (texto.contains("database is locked") || texto.contains("busy")) {
            JsonUtil.enviarErro(resp, HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "banco de dados ocupado, tente novamente");
        } else {
            log("erro de banco de dados", e);
            JsonUtil.enviarErro(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "erro ao acessar o banco de dados");
        }
    }

    // ------------ ajudantes usados pelas classes-filhas ------------

    /** Responde 200 com o objeto em JSON. */
    protected void enviar(HttpServletResponse resp, Object corpo) throws IOException {
        JsonUtil.enviar(resp, HttpServletResponse.SC_OK, corpo);
    }

    protected <T> T lerCorpo(HttpServletRequest req, Class<T> tipo) throws IOException {
        return JsonUtil.lerCorpo(req, tipo);
    }

    /** Lê ?id= da URL. Devolve null se não veio; 400 se não for um número positivo. */
    protected Integer idOpcional(HttpServletRequest req) {
        return inteiroOpcional(req, "id");
    }

    protected int idObrigatorio(HttpServletRequest req) {
        Integer id = idOpcional(req);
        if (id == null) {
            throw ApiException.requisicaoInvalida("id e obrigatorio");
        }
        return id;
    }

    /** Lê um parâmetro numérico opcional da URL (ex.: ?modalidadeId=2). */
    protected Integer inteiroOpcional(HttpServletRequest req, String nome) {
        String bruto = req.getParameter(nome);
        if (bruto == null || bruto.trim().isEmpty()) {
            return null;
        }
        return Validador.idDoTexto(bruto, nome);
    }

    /** Resposta simples de confirmação: {"mensagem": "...", "id": 3}. */
    protected static Map<String, Object> mensagem(String texto, int id) {
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("mensagem", texto);
        corpo.put("id", id);
        return corpo;
    }
}
