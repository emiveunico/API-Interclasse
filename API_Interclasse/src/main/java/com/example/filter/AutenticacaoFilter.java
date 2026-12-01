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
 * Porteiro da API: quase toda rota exige login. Só a raiz ("/") e "/auth/*" são livres
 * (/auth/logout e /auth/me conferem o login dentro do próprio AuthController).
 * Sem login: 401 {"erro": "faca login para continuar"}.
 */
public class AutenticacaoFilter implements Filter {

    @Override
    public void init(FilterConfig config) throws ServletException {
        // nada a preparar
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        if (rotaLivre(RotaUtil.caminho(req)) || SessaoUtil.estaLogado(req)) {
            chain.doFilter(request, response);   // pode passar para o próximo filtro / controller
            return;
        }
        JsonUtil.enviarErro(resp, HttpServletResponse.SC_UNAUTHORIZED, "faca login para continuar");
    }

    @Override
    public void destroy() {
        // nada a liberar
    }

    /** Rotas que não precisam de login. */
    static boolean rotaLivre(String caminho) {
        return "/".equals(caminho) || "/auth".equals(caminho) || caminho.startsWith("/auth/");
    }
}
