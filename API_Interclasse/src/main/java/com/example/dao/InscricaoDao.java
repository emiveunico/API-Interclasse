package com.example.dao;

import com.example.model.Inscricao;
import com.example.util.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Acesso ao banco para a tabela "inscricao". */
public class InscricaoDao implements Dao<Inscricao, Integer> {

    // SELECT base com JOIN: já traz o nome do time e da modalidade junto com a inscrição.
    private static final String SELECT_DETALHADO = """
            SELECT i.id, i.time_id, i.modalidade_id, i.data_inscricao, i.status,
                   t.nome AS time_nome, m.nome AS modalidade_nome
            FROM inscricao i
            JOIN time t ON t.id = i.time_id
            JOIN modalidade m ON m.id = i.modalidade_id
            """;

    @Override
    public List<Inscricao> listar() throws SQLException {
        return listar(null, null, null);
    }

    /**
     * Lista com filtros opcionais (null = não filtra). Só os trechos fixos de SQL são concatenados;
     * os VALORES dos filtros sempre entram por "?" (PreparedStatement), nunca dentro do texto.
     */
    public List<Inscricao> listar(Integer modalidadeId, Integer timeId, String status) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_DETALHADO).append(" WHERE 1 = 1");
        List<Object> valores = new ArrayList<>();
        if (modalidadeId != null) {
            sql.append(" AND i.modalidade_id = ?");
            valores.add(modalidadeId);
        }
        if (timeId != null) {
            sql.append(" AND i.time_id = ?");
            valores.add(timeId);
        }
        if (status != null) {
            sql.append(" AND i.status = ?");
            valores.add(status);
        }
        sql.append(" ORDER BY i.id");

        List<Inscricao> inscricoes = new ArrayList<>();
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < valores.size(); i++) {
                ps.setObject(i + 1, valores.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    inscricoes.add(mapear(rs));
                }
            }
        }
        return inscricoes;
    }

    @Override
    public Inscricao buscarPorId(Integer id) throws SQLException {
        String sql = SELECT_DETALHADO + " WHERE i.id = ?";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /** Inscrição "ativa" do time (PENDENTE ou CONFIRMADA). Devolve null se não tiver nenhuma. */
    public Inscricao buscarAtivaDoTime(int timeId) throws SQLException {
        String sql = SELECT_DETALHADO + " WHERE i.time_id = ? AND i.status <> ? ORDER BY i.id LIMIT 1";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, timeId);
            ps.setString(2, Inscricao.NEGADA);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /** O time está CONFIRMADO nesta modalidade? (usado ao agendar partidas) */
    public boolean timeConfirmadoNaModalidade(int timeId, int modalidadeId) throws SQLException {
        String sql = "SELECT 1 FROM inscricao WHERE time_id = ? AND modalidade_id = ? AND status = ?";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, timeId);
            ps.setInt(2, modalidadeId);
            ps.setString(3, Inscricao.CONFIRMADA);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public Inscricao inserir(Inscricao inscricao) throws SQLException {
        String sql = "INSERT INTO inscricao (time_id, modalidade_id, data_inscricao, status) VALUES (?, ?, ?, ?)";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, inscricao.getTimeId());
            ps.setInt(2, inscricao.getModalidadeId());
            ps.setString(3, inscricao.getDataInscricao());
            ps.setString(4, inscricao.getStatus());
            ps.executeUpdate();
            inscricao.setId(Conexao.idGerado(ps));
        }
        return buscarPorId(inscricao.getId());
    }

    @Override
    public boolean atualizar(Inscricao inscricao) throws SQLException {
        String sql = "UPDATE inscricao SET time_id = ?, modalidade_id = ?, data_inscricao = ?, status = ? WHERE id = ?";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, inscricao.getTimeId());
            ps.setInt(2, inscricao.getModalidadeId());
            ps.setString(3, inscricao.getDataInscricao());
            ps.setString(4, inscricao.getStatus());
            ps.setInt(5, inscricao.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /** Muda só o status (PENDENTE -> CONFIRMADA ou NEGADA). */
    public boolean atualizarStatus(int id, String status) throws SQLException {
        String sql = "UPDATE inscricao SET status = ? WHERE id = ?";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean remover(Integer id) throws SQLException {
        String sql = "DELETE FROM inscricao WHERE id = ?";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Inscricao mapear(ResultSet rs) throws SQLException {
        Inscricao inscricao = new Inscricao();
        inscricao.setId(rs.getInt("id"));
        inscricao.setTimeId(rs.getInt("time_id"));
        inscricao.setModalidadeId(rs.getInt("modalidade_id"));
        inscricao.setDataInscricao(rs.getString("data_inscricao"));
        inscricao.setStatus(rs.getString("status"));
        inscricao.setTimeNome(rs.getString("time_nome"));
        inscricao.setModalidadeNome(rs.getString("modalidade_nome"));
        return inscricao;
    }
}
