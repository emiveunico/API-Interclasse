package com.example.filter;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Libera o frontend (que roda em OUTRA porta, ex.: http://localhost:5500) a chamar esta API.
 * Sem isto o navegador bloqueia as respostas (política CORS) e o login por cookie não funciona.
 *
 * Por padrão só aceita origens locais (localhost / 127.0.0.1). Para liberar outra origem, defina a
 * variável de ambiente INTERCLASSE_CORS_ORIGINS com os endereços separados por vírgula.
 * No frontend use: fetch(url, { credentials: "include" }).
 */
public class CorsFilter implements Filter {

    private static final Pattern ORIGEM_LOCAL =
            Pattern.compile("^https?://(localhost|127\\.0\\.0\\.1)(:\\d{1,5})?$");
    private static final Set<String> ORIGENS_EXTRAS = lerOrigensExtras();

    @Override
    public void init(FilterConfig config) throws ServletException {
        // nada a preparar
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String origem = req.getHeader("Origin");
        if (origemPermitida(origem)) {
            resp.setHeader("Access-Control-Allow-Origin", origem);       // devolve a própria origem (não "*")
            resp.setHeader("Access-Control-Allow-Credentials", "true");  // permite enviar o cookie de sessão
            resp.addHeader("Vary", "Origin");
            resp.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, PATCH, DELETE, OPTIONS");
            resp.setHeader("Access-Control-Allow-Headers", "Content-Type, Accept, X-Requested-With");
            resp.setHeader("Access-Control-Max-Age", "3600");
        }

        // "Preflight": antes de um POST/PUT com JSON o navegador pergunta com OPTIONS se pode.
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
            return;
        }
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // nada a liberar
    }

    public static boolean origemPermitida(String origem) {
        return origem != null && (ORIGEM_LOCAL.matcher(origem).matches() || ORIGENS_EXTRAS.contains(origem));
    }

    private static Set<String> lerOrigensExtras() {
        Set<String> extras = new HashSet<>();
        String variavel = System.getenv("INTERCLASSE_CORS_ORIGINS");
        if (variavel != null) {
            for (String origem : variavel.split(",")) {
                if (!origem.trim().isEmpty()) {
                    extras.add(origem.trim());
                }
            }
        }
        return extras;
    }
}
