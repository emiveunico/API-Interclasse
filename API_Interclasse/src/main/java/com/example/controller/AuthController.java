package com.example.controller;

import com.example.dao.UsuarioDao;
import com.example.exception.ApiException;
import com.example.model.Usuario;
import com.example.util.SenhaUtil;
import com.example.util.SessaoUtil;
import com.example.util.Validador;
import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * /api/auth/*: cadastro, login, logout e "quem sou eu".
 *   POST /auth/registrar              cadastra PARTICIPANTE (livre)
 *   POST /auth/registrar-organizador  cadastra ORGANIZADOR (exige a chave mestra)
 *   POST /auth/login                  cria a sessão
 *   POST /auth/logout                 encerra a sessão (logado)
 *   GET  /auth/me                     dados de quem está logado (logado)
 */
public class AuthController extends BaseController {

    private static final long serialVersionUID = 1L;

    private final transient UsuarioDao usuarioDao = new UsuarioDao();

    /** Corpo JSON aceito: nome, email, senha e (só no registrar-organizador) chaveMestra. */
    public static class Entrada {
        String nome;
        String email;
        String senha;
        String chaveMestra;
    }

    @Override
    protected void post(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        switch (acao(req)) {
            case "/registrar":
                registrar(req, resp, false);
                break;
            case "/registrar-organizador":
                registrar(req, resp, true);
                break;
            case "/login":
                login(req, resp);
                break;
            case "/logout":
                logout(req, resp);
                break;
            default:
                throw ApiException.naoEncontrado("rota nao encontrada");
        }
    }

    @Override
    protected void get(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        if ("/me".equals(acao(req))) {
            me(req, resp);
        } else {
            throw ApiException.naoEncontrado("rota nao encontrada");
        }
    }

    private void registrar(HttpServletRequest req, HttpServletResponse resp, boolean organizador)
            throws SQLException, IOException {
        Entrada e = lerCorpo(req, Entrada.class);

        if (vazio(e.nome) || vazio(e.email) || vazio(e.senha)) {
            throw ApiException.requisicaoInvalida("nome, email e senha sao obrigatorios");
        }
        String nome = Validador.textoObrigatorio(e.nome, "nome", 100);
        String email = Validador.email(e.email);
        if (e.senha.length() < 6) {
            throw ApiException.requisicaoInvalida("senha deve ter pelo menos 6 caracteres");
        }
        if (e.senha.length() > 100) {
            throw ApiException.requisicaoInvalida("senha deve ter no maximo 100 caracteres");
        }

        if (organizador) {
            if (vazio(e.chaveMestra)) {
                throw ApiException.requisicaoInvalida("chaveMestra e obrigatoria");
            }
            if (!usuarioDao.chaveMestraValida(e.chaveMestra.trim())) {
                throw ApiException.proibido("chave mestra invalida");
            }
        }
        if (usuarioDao.buscarPorEmail(email) != null) {
            throw ApiException.conflito("email ja cadastrado");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(nome);
        usuario.setEmail(email);
        usuario.setSenha(SenhaUtil.gerarHash(e.senha));   // guarda o HASH, nunca a senha
        usuario.setTipo(organizador ? Usuario.ORGANIZADOR : Usuario.PARTICIPANTE);
        enviar(resp, usuarioDao.inserir(usuario));         // a senha não sai no JSON (campo transient)
    }

    private void login(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        Entrada e = lerCorpo(req, Entrada.class);
        if (vazio(e.email) || e.senha == null || e.senha.isEmpty()) {
            throw ApiException.requisicaoInvalida("email e senha sao obrigatorios");
        }
        Usuario usuario = usuarioDao.buscarPorEmail(e.email.trim().toLowerCase(Locale.ROOT));
        // Mesma mensagem para "email não existe" e "senha errada": não revela quais emails estão cadastrados.
        if (usuario == null || !SenhaUtil.conferir(e.senha, usuario.getSenha())) {
            throw ApiException.naoAutenticado("email ou senha invalidos");
        }
        SessaoUtil.iniciar(req, usuario);
        enviar(resp, usuario);
    }

    private void logout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        exigirLogin(req);
        SessaoUtil.encerrar(req);
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("mensagem", "logout realizado");
        enviar(resp, corpo);
    }

    private void me(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        int id = exigirLogin(req);
        Usuario usuario = usuarioDao.buscarPorId(id);
        if (usuario == null) {   // usuário apagado enquanto a sessão ainda existia
            SessaoUtil.encerrar(req);
            throw ApiException.naoAutenticado("faca login para continuar");
        }
        enviar(resp, usuario);
    }

    private int exigirLogin(HttpServletRequest req) {
        Integer id = SessaoUtil.usuarioId(req);
        if (id == null) {
            throw ApiException.naoAutenticado("faca login para continuar");
        }
        return id;
    }

    /** Parte da URL depois de /auth (ex.: "/login"), sem barra no final. */
    private String acao(HttpServletRequest req) {
        String caminho = req.getPathInfo();
        if (caminho == null) {
            return "";
        }
        while (caminho.length() > 1 && caminho.endsWith("/")) {
            caminho = caminho.substring(0, caminho.length() - 1);
        }
        return caminho;
    }

    private boolean vazio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }
}
