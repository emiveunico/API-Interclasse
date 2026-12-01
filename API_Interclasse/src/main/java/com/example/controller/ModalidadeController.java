package com.example.controller;

import com.example.dao.Dao;
import com.example.dao.ModalidadeDao;
import com.example.exception.ApiException;
import com.example.model.Modalidade;
import com.example.util.Validador;
import java.sql.SQLException;

/**
 * /api/modalidades (e /api/admin/modalidades): CRUD de modalidades (Atividade 5).
 * Ativar/desativar = PUT com {"ativo": 1} ou {"ativo": 0}.
 */
public class ModalidadeController extends CrudController<Modalidade, ModalidadeController.Entrada> {

    private static final long serialVersionUID = 1L;

    private final transient ModalidadeDao modalidadeDao = new ModalidadeDao();

    /** Corpo JSON aceito: {"nome": "FUTSAL", "ativo": 1} */
    public static class Entrada {
        String nome;
        Integer ativo;
    }

    public ModalidadeController() {
        super("modalidade nao encontrada");
    }

    @Override
    protected Dao<Modalidade, Integer> dao() {
        return modalidadeDao;
    }

    @Override
    protected Class<Entrada> tipoEntrada() {
        return Entrada.class;
    }

    @Override
    protected Modalidade criar(Entrada e) throws SQLException {
        Modalidade modalidade = new Modalidade();
        modalidade.setNome(nomeSemRepetir(e.nome, 0));
        modalidade.setAtivo(e.ativo == null ? 1 : validarAtivo(e.ativo));   // nasce ativa por padrão
        return modalidade;
    }

    @Override
    protected void aplicar(Entrada e, Modalidade modalidade) throws SQLException {
        if (e.nome != null) {
            modalidade.setNome(nomeSemRepetir(e.nome, modalidade.getId()));
        }
        if (e.ativo != null) {
            modalidade.setAtivo(validarAtivo(e.ativo));
        }
    }

    /** Nome obrigatório e que ainda não exista em OUTRA modalidade (idAtual = 0 na criação). */
    private String nomeSemRepetir(String texto, int idAtual) throws SQLException {
        String nome = Validador.textoObrigatorio(texto, "nome", 100);
        Modalidade outra = modalidadeDao.buscarPorNome(nome);
        if (outra != null && outra.getId() != idAtual) {
            throw ApiException.conflito("ja existe uma modalidade com esse nome");
        }
        return nome;
    }

    private int validarAtivo(Integer ativo) {
        if (ativo != 0 && ativo != 1) {
            throw ApiException.requisicaoInvalida("ativo deve ser 0 ou 1");
        }
        return ativo;
    }
}
