package com.example.util;

import com.example.model.Usuario;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/**
 * Guarda e consulta quem está logado. Usa a sessão do servidor (HttpSession):
 * o navegador recebe só um cookie (JSESSIONID) e o servidor guarda o usuarioId e o tipo.
 */
public final class SessaoUtil {

    private static final String USUARIO_ID = "usuarioId";
    private static final String TIPO = "tipo";
    private static final int TEMPO_MAXIMO_SEGUNDOS = 2 * 60 * 60;

    private SessaoUtil() {
    }

    public static void iniciar(HttpServletRequest req, Usuario usuario) {
        // Descarta a sessão antiga e cria outra: evita "fixação de sessão" (reaproveitar um id antigo).
        HttpSession antiga = req.getSession(false);
        if (antiga != null) {
            antiga.invalidate();
        }
        HttpSession sessao = req.getSession(true);
        sessao.setAttribute(USUARIO_ID, usuario.getId());
        sessao.setAttribute(TIPO, usuario.getTipo());
        sessao.setMaxInactiveInterval(TEMPO_MAXIMO_SEGUNDOS);
    }

    public static void encerrar(HttpServletRequest req) {
        HttpSession sessao = req.getSession(false);
        if (sessao != null) {
            sessao.invalidate();
        }
    }

    /** Id do usuário logado, ou null se ninguém estiver logado. */
    public static Integer usuarioId(HttpServletRequest req) {
        HttpSession sessao = req.getSession(false);   // false = não cria sessão nova
        if (sessao == null) {
            return null;
        }
        Object id = sessao.getAttribute(USUARIO_ID);
        return (id instanceof Integer) ? (Integer) id : null;
    }

    public static String tipo(HttpServletRequest req) {
        HttpSession sessao = req.getSession(false);
        if (sessao == null) {
            return null;
        }
        Object tipo = sessao.getAttribute(TIPO);
        return (tipo instanceof String) ? (String) tipo : null;
    }

    public static boolean estaLogado(HttpServletRequest req) {
        return usuarioId(req) != null;
    }

    public static boolean isOrganizador(HttpServletRequest req) {
        return Usuario.ORGANIZADOR.equals(tipo(req));
    }
}
