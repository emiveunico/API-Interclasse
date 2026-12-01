package com.example.controller;

import com.example.dao.Dao;
import com.example.dao.TimeDao;
import com.example.model.Time;
import com.example.util.Validador;

/** /api/times (e /api/admin/times): CRUD de times. O esqueleto vem do CrudController. */
public class TimeController extends CrudController<Time, TimeController.Entrada> {

    private static final long serialVersionUID = 1L;

    private final transient TimeDao timeDao = new TimeDao();

    /** Corpo JSON aceito: {"nome": "...", "cor": "...", "responsavel": "...", "contato": "..."} */
    public static class Entrada {
        String nome;
        String cor;
        String responsavel;
        String contato;
    }

    public TimeController() {
        super("time nao encontrado");
    }

    @Override
    protected Dao<Time, Integer> dao() {
        return timeDao;
    }

    @Override
    protected Class<Entrada> tipoEntrada() {
        return Entrada.class;
    }

    @Override
    protected Time criar(Entrada e) {
        Time time = new Time();
        time.setNome(Validador.textoObrigatorio(e.nome, "nome", 100));
        time.setCor(Validador.textoOpcional(e.cor, "cor", 50));
        time.setResponsavel(Validador.textoOpcional(e.responsavel, "responsavel", 100));
        time.setContato(Validador.textoOpcional(e.contato, "contato", 100));
        return time;
    }

    @Override
    protected void aplicar(Entrada e, Time time) {
        // Só muda o que veio no JSON; campo ausente (null) mantém o valor atual.
        if (e.nome != null) {
            time.setNome(Validador.textoObrigatorio(e.nome, "nome", 100));
        }
        if (e.cor != null) {
            time.setCor(Validador.textoOpcional(e.cor, "cor", 50));
        }
        if (e.responsavel != null) {
            time.setResponsavel(Validador.textoOpcional(e.responsavel, "responsavel", 100));
        }
        if (e.contato != null) {
            time.setContato(Validador.textoOpcional(e.contato, "contato", 100));
        }
    }
}
