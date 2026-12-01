package com.example.dao;

import java.sql.SQLException;
import java.util.List;

/**
 * Contrato dos 5 métodos CRUD (Atividade 3). Toda classe DAO "assina" esta interface.
 * Genéricos: T = tipo da entidade (Time, Turma...); ID = tipo da chave primária (Integer, String).
 */
public interface Dao<T, ID> {

    /** Todos os registros. */
    List<T> listar() throws SQLException;

    /** Um registro pelo id, ou null se não existir. */
    T buscarPorId(ID id) throws SQLException;

    /** Salva um registro novo e devolve ele já com o id gerado pelo banco. */
    T inserir(T objeto) throws SQLException;

    /** Atualiza um registro existente. true = alguma linha foi alterada. */
    boolean atualizar(T objeto) throws SQLException;

    /** Apaga pelo id. true = alguma linha foi removida. */
    boolean remover(ID id) throws SQLException;
}
