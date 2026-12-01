package com.example.controller;

import com.example.dao.ConfiguracaoDao;
import com.example.dao.InscricaoDao;
import com.example.dao.ModalidadeDao;
import com.example.dao.PartidaDao;
import com.example.exception.ApiException;
import com.example.model.Modalidade;
import com.example.model.Partida;
import com.example.model.RegrasPontuacao;
import com.example.util.RotaUtil;
import com.example.util.Validador;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * /api/partidas (Atividades 7 e 10).
 *   GET    ?id= | ?modalidadeId= & ?status= & ?data=        lista com filtros / detalha (logado)
 *   POST   {modalidadeId, timeAId, timeBId, data, hora, local, fase}   agenda a partida (organizador)
 *   PUT ou PATCH  ?id=  {placarA, placarB, data, hora, local, fase, status}   atualiza (organizador)
 *   POST   ?id=1&acao=finalizar    (também aceita ?id=1/finalizar)    finaliza (organizador)
 *   DELETE ?id=                                              remove partida não finalizada (organizador)
 */
public class PartidaController extends BaseController {

    private static final long serialVersionUID = 1L;

    private final transient PartidaDao partidaDao = new PartidaDao();
    private final transient ModalidadeDao modalidadeDao = new ModalidadeDao();
    private final transient InscricaoDao inscricaoDao = new InscricaoDao();
    private final transient ConfiguracaoDao configuracaoDao = new ConfiguracaoDao();

    /** Corpo JSON aceito (todos os campos são opcionais; cada operação exige os que precisa). */
    public static class Entrada {
        Integer modalidadeId;
        Integer timeAId;
        Integer timeBId;
        Integer placarA;
        Integer placarB;
        String data;
        String hora;
        String local;
        String fase;
        String status;
    }

    // ------------------------------------------------------------------ GET

    @Override
    protected void get(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        Integer id = idOpcional(req);
        if (id != null) {
            enviar(resp, obterOuFalhar(id));
            return;
        }
        Integer modalidadeId = inteiroOpcional(req, "modalidadeId");
        String status = req.getParameter("status");
        if (status != null && !status.trim().isEmpty()) {
            status = Validador.umDe(status, "status", Partida.AGENDADA, Partida.EM_ANDAMENTO,
                    Partida.FINALIZADA, Partida.CANCELADA);
        } else {
            status = null;
        }
        String data = Validador.data(req.getParameter("data"), "data");
        enviar(resp, partidaDao.listar(modalidadeId, status, data));
    }

    // ------------------------------------------------------------------ POST (agendar ou finalizar)

    @Override
    protected void post(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        String[] idEAcao = RotaUtil.separarIdEAcao(req.getParameter("id"), req.getParameter("acao"));
        String idTexto = idEAcao[0];
        String acao = idEAcao[1];

        if (idTexto == null) {
            if (acao != null) {
                throw ApiException.requisicaoInvalida("id e obrigatorio para a acao " + acao);
            }
            agendar(req, resp);
            return;
        }
        int id = Validador.idDoTexto(idTexto, "id");
        if ("finalizar".equalsIgnoreCase(acao)) {
            finalizar(id, resp);
            return;
        }
        throw ApiException.requisicaoInvalida("acao invalida (use acao=finalizar)");
    }

    /** Agenda uma partida nova. Validamos primeiro o FORMATO dos dados (400) e depois as REGRAS no banco (404/409). */
    private void agendar(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        Entrada e = lerCorpo(req, Entrada.class);

        int modalidadeId = Validador.inteiroPositivo(e.modalidadeId, "modalidadeId");
        int timeAId = Validador.inteiroPositivo(e.timeAId, "timeAId");
        int timeBId = Validador.inteiroPositivo(e.timeBId, "timeBId");
        if (timeAId == timeBId) {
            throw ApiException.requisicaoInvalida("Os times devem ser diferentes");
        }
        String data = Validador.data(e.data, "data");
        String hora = Validador.hora(e.hora, "hora");
        String local = Validador.textoOpcional(e.local, "local", 100);
        String fase = (e.fase == null || e.fase.trim().isEmpty())
                ? Partida.AVULSO
                : Validador.umDe(e.fase, "fase", Partida.AVULSO, Partida.GRUPOS, Partida.QUARTAS,
                        Partida.SEMI, Partida.FINAL);

        Modalidade modalidade = modalidadeDao.buscarPorId(modalidadeId);
        if (modalidade == null) {
            throw ApiException.naoEncontrado("modalidade nao encontrada");
        }
        if (modalidade.getAtivo() != 1) {
            throw ApiException.conflito("modalidade inativa: nao aceita novas partidas");
        }
        // Regra 5.2: os dois times precisam estar CONFIRMADOS na mesma modalidade.
        if (!inscricaoDao.timeConfirmadoNaModalidade(timeAId, modalidadeId)
                || !inscricaoDao.timeConfirmadoNaModalidade(timeBId, modalidadeId)) {
            throw ApiException.conflito("Os dois times precisam estar confirmados na mesma modalidade");
        }

        Partida partida = new Partida();
        partida.setModalidadeId(modalidadeId);
        partida.setTimeAId(timeAId);
        partida.setTimeBId(timeBId);
        partida.setPlacarA(0);
        partida.setPlacarB(0);
        partida.setData(data);
        partida.setHora(hora);
        partida.setLocal(local);
        partida.setFase(fase);
        partida.setStatus(Partida.AGENDADA);
        enviar(resp, partidaDao.inserir(partida));
    }

    /** Finaliza a partida; a partir daí ela entra na classificação e o placar não muda mais. */
    private void finalizar(int id, HttpServletResponse resp) throws SQLException, IOException {
        Partida partida = obterOuFalhar(id);
        if (Partida.FINALIZADA.equals(partida.getStatus())) {
            throw ApiException.conflito("Partida ja esta finalizada");
        }
        if (Partida.CANCELADA.equals(partida.getStatus())) {
            throw ApiException.conflito("Partida cancelada nao pode ser finalizada");
        }
        // Atividade 10: se PERMITE_EMPATE = 0, partida empatada não pode ser finalizada.
        RegrasPontuacao regras = configuracaoDao.carregarRegras();
        if (!regras.isPermiteEmpate() && partida.getPlacarA() == partida.getPlacarB()) {
            throw ApiException.conflito("empate nao permitido (PERMITE_EMPATE = 0): ajuste o placar antes de finalizar");
        }
        partidaDao.atualizarStatus(id, Partida.FINALIZADA);
        enviar(resp, partidaDao.buscarPorId(id));
    }

    // ------------------------------------------------------------------ PUT / PATCH (atualizar)

    @Override
    protected void put(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        atualizar(req, resp);
    }

    @Override
    protected void patch(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        atualizar(req, resp);
    }

    /** Atualização parcial: só muda os campos que vieram no JSON. Regra 5.2: não mexe em partida finalizada. */
    private void atualizar(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        int id = idObrigatorio(req);
        Partida partida = obterOuFalhar(id);
        if (Partida.FINALIZADA.equals(partida.getStatus())) {
            throw ApiException.conflito("Partida finalizada nao pode ser alterada (nem o placar)");
        }
        if (Partida.CANCELADA.equals(partida.getStatus())) {
            throw ApiException.conflito("Partida cancelada nao pode ser alterada");
        }
        Entrada e = lerCorpo(req, Entrada.class);

        if (e.placarA != null) {
            partida.setPlacarA(Validador.inteiroNaoNegativo(e.placarA, "placarA"));
        }
        if (e.placarB != null) {
            partida.setPlacarB(Validador.inteiroNaoNegativo(e.placarB, "placarB"));
        }
        if (e.data != null) {
            partida.setData(Validador.data(e.data, "data"));
        }
        if (e.hora != null) {
            partida.setHora(Validador.hora(e.hora, "hora"));
        }
        if (e.local != null) {
            partida.setLocal(Validador.textoOpcional(e.local, "local", 100));
        }
        if (e.fase != null) {
            partida.setFase(Validador.umDe(e.fase, "fase", Partida.AVULSO, Partida.GRUPOS, Partida.QUARTAS,
                    Partida.SEMI, Partida.FINAL));
        }
        if (e.status != null) {
            // FINALIZADA só pelo "finalizar", porque ele confere a regra do empate.
            partida.setStatus(Validador.umDe(e.status, "status", Partida.AGENDADA, Partida.EM_ANDAMENTO,
                    Partida.CANCELADA));
        }
        partidaDao.atualizar(partida);
        enviar(resp, partidaDao.buscarPorId(id));
    }

    // ------------------------------------------------------------------ DELETE

    @Override
    protected void delete(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        int id = idObrigatorio(req);
        Partida partida = obterOuFalhar(id);
        if (Partida.FINALIZADA.equals(partida.getStatus())) {
            throw ApiException.conflito("Partida finalizada nao pode ser removida");
        }
        partidaDao.remover(id);
        enviar(resp, mensagem("partida removida com sucesso", id));
    }

    private Partida obterOuFalhar(int id) throws SQLException {
        Partida partida = partidaDao.buscarPorId(id);
        if (partida == null) {
            throw ApiException.naoEncontrado("partida nao encontrada");
        }
        return partida;
    }
}
