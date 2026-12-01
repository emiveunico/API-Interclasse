package com.example.controller;

import com.example.dao.ConfiguracaoDao;
import com.example.dao.ModalidadeDao;
import com.example.dao.PartidaDao;
import com.example.dao.TimeDao;
import com.example.exception.ApiException;
import com.example.model.LinhaClassificacao;
import com.example.model.Partida;
import com.example.model.RegrasPontuacao;
import com.example.model.Time;
import com.example.service.ClassificacaoService;
import com.example.util.CsvUtil;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * GET /api/classificacao?modalidadeId=1  (Atividade 9, logado)
 * GET /api/classificacao?modalidadeId=1&formato=csv  baixa a tabela em CSV (Bônus 17)
 * O controller só junta os dados (DAOs) e entrega para o ClassificacaoService calcular.
 */
public class ClassificacaoController extends BaseController {

    private static final long serialVersionUID = 1L;

    private final transient ModalidadeDao modalidadeDao = new ModalidadeDao();
    private final transient TimeDao timeDao = new TimeDao();
    private final transient PartidaDao partidaDao = new PartidaDao();
    private final transient ConfiguracaoDao configuracaoDao = new ConfiguracaoDao();
    private final transient ClassificacaoService classificacaoService = new ClassificacaoService();

    @Override
    protected void get(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        Integer modalidadeId = inteiroOpcional(req, "modalidadeId");
        if (modalidadeId == null) {
            throw ApiException.requisicaoInvalida("modalidadeId e obrigatorio");
        }
        if (modalidadeDao.buscarPorId(modalidadeId) == null) {
            throw ApiException.naoEncontrado("Modalidade nao encontrada");
        }

        List<Time> times = timeDao.listarConfirmadosNaModalidade(modalidadeId);
        List<Partida> partidas = partidaDao.listarFinalizadasDaModalidade(modalidadeId);
        RegrasPontuacao regras = configuracaoDao.carregarRegras();
        List<LinhaClassificacao> tabela = classificacaoService.calcular(times, partidas, regras);

        String formato = req.getParameter("formato");
        if (formato == null || formato.trim().isEmpty() || "json".equalsIgnoreCase(formato.trim())) {
            enviar(resp, tabela);
        } else if ("csv".equalsIgnoreCase(formato.trim())) {
            enviarCsv(resp, modalidadeId, tabela);
        } else {
            throw ApiException.requisicaoInvalida("formato deve ser json ou csv");
        }
    }

    private void enviarCsv(HttpServletResponse resp, int modalidadeId, List<LinhaClassificacao> tabela)
            throws IOException {
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.setContentType("text/csv");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Content-Disposition",
                "attachment; filename=\"classificacao-modalidade-" + modalidadeId + ".csv\"");
        resp.getWriter().write(CsvUtil.classificacao(tabela));
    }
}
