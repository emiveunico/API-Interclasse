package com.example.controller;

import com.example.dao.Dao;
import com.example.dao.TurmaDao;
import com.example.model.Turma;
import com.example.util.Validador;

/** /api/turmas (e /api/admin/turmas): CRUD de turmas (Atividade 4). */
public class TurmaController extends CrudController<Turma, TurmaController.Entrada> {

    private static final long serialVersionUID = 1L;

    private final transient TurmaDao turmaDao = new TurmaDao();

    /** Corpo JSON aceito: {"nome": "2º DS", "curso": "Desenvolvimento de Sistemas", "ano": 2} */
    public static class Entrada {
        String nome;
        String curso;
        Integer ano;
    }

    public TurmaController() {
        super("turma nao encontrada");
    }

    @Override
    protected Dao<Turma, Integer> dao() {
        return turmaDao;
    }

    @Override
    protected Class<Entrada> tipoEntrada() {
        return Entrada.class;
    }

    @Override
    protected Turma criar(Entrada e) {
        Turma turma = new Turma();
        turma.setNome(Validador.textoObrigatorio(e.nome, "nome", 100));
        turma.setCurso(Validador.textoObrigatorio(e.curso, "curso", 100));
        turma.setAno(Validador.inteiroPositivo(e.ano, "ano"));
        return turma;
    }

    @Override
    protected void aplicar(Entrada e, Turma turma) {
        if (e.nome != null) {
            turma.setNome(Validador.textoObrigatorio(e.nome, "nome", 100));
        }
        if (e.curso != null) {
            turma.setCurso(Validador.textoObrigatorio(e.curso, "curso", 100));
        }
        if (e.ano != null) {
            turma.setAno(Validador.inteiroPositivo(e.ano, "ano"));
        }
    }
}
