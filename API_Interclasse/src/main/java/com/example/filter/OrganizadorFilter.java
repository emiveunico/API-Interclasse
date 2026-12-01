package com.example.filter;

import com.example.util.JsonUtil;
import com.example.util.RotaUtil;
import com.example.util.SessaoUtil;
import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Controle de permissão (Atividade 11). Só ORGANIZADOR pode:
 *  - acessar qualquer rota que comece com /admin/ ;
 *  - ESCREVER (POST, PUT, PATCH, DELETE) em qualquer rota.
 * Exceções: /auth/* (login, cadastro, logout) e POST /inscricoes (o participante inscreve o time).
 * Participante tentando: 403 {"erro": "acesso restrito a organizadores"}.
 * Leitura (GET) fica liberada para qualquer usuário logado.
 */
public class OrganizadorFilter implements Filter {

    @Override
    public void init(FilterConfig config) throws ServletException {
        // nada a preparar
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        boolean precisa = precisaSerOrganizador(req.getMethod(), RotaUtil.caminho(req));
        if (precisa && !SessaoUtil.isOrganizador(req)) {
            JsonUtil.enviarErro(resp, HttpServletResponse.SC_FORBIDDEN, "acesso restrito a organizadores");
            return;
        }
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // nada a liberar
    }

    /** Regra de permissão em um lugar só: para liberar outra rota a participantes, edite aqui. */
    static boolean precisaSerOrganizador(String metodo, String caminho) {
        String verbo = metodo.toUpperCase();
        boolean rotaAdmin = "/admin".equals(caminho) || caminho.startsWith("/admin/");
        boolean leitura = "GET".equals(verbo) || "HEAD".equals(verbo) || "OPTIONS".equals(verbo);
        boolean escritaLiberada = "/auth".equals(caminho) || caminho.startsWith("/auth/")
                || ("POST".equals(verbo) && "/inscricoes".equals(caminho));
        return rotaAdmin || (!leitura && !escritaLiberada);
    }
}
