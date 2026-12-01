package com.example.controller;

import com.example.exception.ApiException;
import com.example.util.RotaUtil;
import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Raiz da API (GET /api/) e também a resposta 404 em JSON para qualquer rota que não exista
 * (no web.xml ela está mapeada em "/", que é o "servlet padrão" do Tomcat).
 */
public class ApiController extends BaseController {

    private static final long serialVersionUID = 1L;

    @Override
    protected void get(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        if (!"/".equals(RotaUtil.caminho(req))) {
            throw rotaNaoEncontrada();
        }
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("api", "API Interclasse ETEC");
        info.put("status", "online");
        info.put("versao", "1.0");
        enviar(resp, info);
    }

    @Override
    protected void post(HttpServletRequest req, HttpServletResponse resp) {
        throw rotaNaoEncontrada();
    }

    @Override
    protected void put(HttpServletRequest req, HttpServletResponse resp) {
        throw rotaNaoEncontrada();
    }

    @Override
    protected void patch(HttpServletRequest req, HttpServletResponse resp) {
        throw rotaNaoEncontrada();
    }

    @Override
    protected void delete(HttpServletRequest req, HttpServletResponse resp) {
        throw rotaNaoEncontrada();
    }

    private ApiException rotaNaoEncontrada() {
        return ApiException.naoEncontrado("rota nao encontrada");
    }
}
