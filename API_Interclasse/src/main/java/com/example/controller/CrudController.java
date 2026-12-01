package com.example.controller;

import com.example.dao.Dao;
import com.example.exception.ApiException;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Controller genérico de CRUD completo (GET, POST, PUT, DELETE), usado por Time, Turma e Modalidade.
 * O "esqueleto" (ler id, buscar, responder, tratar 404) fica aqui UMA vez; cada filha só diz
 *   - qual DAO usar,
 *   - qual classe representa o JSON de entrada,
 *   - como VALIDAR e montar a entidade (criar) ou aplicar mudanças (aplicar).
 *
 * @param <T> entidade (Time, Turma...)
 * @param <E> classe do corpo JSON de entrada (campos que o cliente envia)
 */
public abstract class CrudController<T, E> extends BaseController {

    private static final long serialVersionUID = 1L;

    private final String mensagemNaoEncontrado;

    protected CrudController(String mensagemNaoEncontrado) {
        this.mensagemNaoEncontrado = mensagemNaoEncontrado;
    }

    // ------------ o que cada filha precisa informar ------------

    protected abstract Dao<T, Integer> dao();

    protected abstract Class<E> tipoEntrada();

    /** Valida o corpo do POST e monta uma entidade nova. Lança ApiException 400 se algo estiver errado. */
    protected abstract T criar(E entrada) throws SQLException;

    /** Valida o corpo do PUT e aplica só os campos enviados na entidade que já existe. */
    protected abstract void aplicar(E entrada, T existente) throws SQLException;

    // ------------ o esqueleto do CRUD ------------

    @Override
    protected void get(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        Integer id = idOpcional(req);
        if (id == null) {
            enviar(resp, dao().listar());
        } else {
            enviar(resp, obterOuFalhar(id));
        }
    }

    @Override
    protected void post(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        E entrada = lerCorpo(req, tipoEntrada());
        T nova = criar(entrada);
        enviar(resp, dao().inserir(nova));
    }

    @Override
    protected void put(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        int id = idObrigatorio(req);
        T existente = obterOuFalhar(id);
        E entrada = lerCorpo(req, tipoEntrada());
        aplicar(entrada, existente);
        dao().atualizar(existente);
        enviar(resp, dao().buscarPorId(id));
    }

    @Override
    protected void delete(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        int id = idObrigatorio(req);
        obterOuFalhar(id);
        dao().remover(id);   // se o registro estiver em uso, o banco recusa e o BaseController responde 409
        enviar(resp, mensagem("removido com sucesso", id));
    }

    /** Busca pelo id ou lança 404. */
    protected T obterOuFalhar(int id) throws SQLException {
        T encontrado = dao().buscarPorId(id);
        if (encontrado == null) {
            throw ApiException.naoEncontrado(mensagemNaoEncontrado);
        }
        return encontrado;
    }
}
