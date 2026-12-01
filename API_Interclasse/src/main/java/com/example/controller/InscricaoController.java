package com.example.controller;

import com.example.dao.InscricaoDao;
import com.example.dao.ModalidadeDao;
import com.example.dao.PartidaDao;
import com.example.dao.TimeDao;
import com.example.exception.ApiException;
import com.example.model.Inscricao;
import com.example.model.Modalidade;
import com.example.util.Validador;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * /api/inscricoes (Atividade 6).
 *   GET    ?id= | ?modalidadeId= | ?timeId= | ?status=   lista / detalha (logado)
 *   POST   {timeId, modalidadeId}                        inscreve o time; nasce PENDENTE (logado)
 *   PUT    ?id=  {status: CONFIRMADA|NEGADA}             organizador decide
 *   DELETE ?id=                                          organizador cancela a inscrição
 */
public class InscricaoController extends BaseController {

    private static final long serialVersionUID = 1L;

    private final transient InscricaoDao inscricaoDao = new InscricaoDao();
    private final transient TimeDao timeDao = new TimeDao();
    private final transient ModalidadeDao modalidadeDao = new ModalidadeDao();
    private final transient PartidaDao partidaDao = new PartidaDao();

    /** Corpo JSON aceito: {"timeId": 1, "modalidadeId": 1} ou {"status": "CONFIRMADA"} */
    public static class Entrada {
        Integer timeId;
        Integer modalidadeId;
        String status;
    }

    @Override
    protected void get(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        Integer id = idOpcional(req);
        if (id != null) {
            enviar(resp, obterOuFalhar(id));
            return;
        }
        Integer modalidadeId = inteiroOpcional(req, "modalidadeId");
        Integer timeId = inteiroOpcional(req, "timeId");
        String status = req.getParameter("status");
        if (status != null && !status.trim().isEmpty()) {
            status = Validador.umDe(status, "status", Inscricao.PENDENTE, Inscricao.CONFIRMADA, Inscricao.NEGADA);
        } else {
            status = null;
        }
        enviar(resp, inscricaoDao.listar(modalidadeId, timeId, status));
    }

    @Override
    protected void post(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        Entrada e = lerCorpo(req, Entrada.class);
        int timeId = Validador.inteiroPositivo(e.timeId, "timeId");
        int modalidadeId = Validador.inteiroPositivo(e.modalidadeId, "modalidadeId");

        if (timeDao.buscarPorId(timeId) == null) {
            throw ApiException.naoEncontrado("time nao encontrado");
        }
        Modalidade modalidade = modalidadeDao.buscarPorId(modalidadeId);
        if (modalidade == null) {
            throw ApiException.naoEncontrado("modalidade nao encontrada");
        }
        if (modalidade.getAtivo() != 1) {
            throw ApiException.conflito("modalidade inativa: nao aceita novas inscricoes");
        }
        // Regra 5.1: um time participa de no máximo 1 modalidade por vez.
        if (inscricaoDao.buscarAtivaDoTime(timeId) != null) {
            throw ApiException.conflito("Time ja esta inscrito em uma modalidade");
        }

        Inscricao inscricao = new Inscricao();
        inscricao.setTimeId(timeId);
        inscricao.setModalidadeId(modalidadeId);
        inscricao.setDataInscricao(LocalDate.now().toString());
        inscricao.setStatus(Inscricao.PENDENTE);   // toda inscrição nasce PENDENTE
        enviar(resp, inscricaoDao.inserir(inscricao));
    }

    @Override
    protected void put(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        int id = idObrigatorio(req);
        Inscricao inscricao = obterOuFalhar(id);
        Entrada e = lerCorpo(req, Entrada.class);

        String novoStatus = Validador.umDe(e.status, "status", Inscricao.CONFIRMADA, Inscricao.NEGADA);
        // Só uma inscrição PENDENTE pode ser decidida (PENDENTE -> CONFIRMADA ou NEGADA).
        if (!Inscricao.PENDENTE.equals(inscricao.getStatus())) {
            throw ApiException.conflito("inscricao ja foi analisada (status atual: " + inscricao.getStatus() + ")");
        }
        inscricaoDao.atualizarStatus(id, novoStatus);
        enviar(resp, inscricaoDao.buscarPorId(id));
    }

    @Override
    protected void delete(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        int id = idObrigatorio(req);
        Inscricao inscricao = obterOuFalhar(id);
        if (partidaDao.existePartidaDoTimeNaModalidade(inscricao.getTimeId(), inscricao.getModalidadeId())) {
            throw ApiException.conflito("inscricao possui partidas: remova as partidas antes");
        }
        inscricaoDao.remover(id);
        enviar(resp, mensagem("inscricao removida com sucesso", id));
    }

    private Inscricao obterOuFalhar(int id) throws SQLException {
        Inscricao inscricao = inscricaoDao.buscarPorId(id);
        if (inscricao == null) {
            throw ApiException.naoEncontrado("inscricao nao encontrada");
        }
        return inscricao;
    }
}
