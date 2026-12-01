package com.example.dao;

import com.example.model.Partida;
import com.example.util.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Acesso ao banco para a tabela "partida". */
public class PartidaDao implements Dao<Partida, Integer> {

    // O mesmo "time" é ligado duas vezes (apelidos ta e tb): uma para o time A e outra para o time B.
    private static final String SELECT_DETALHADO = """
            SELECT p.id, p.modalidade_id, p.time_a_id, p.time_b_id, p.placar_a, p.placar_b,
                   p.data, p.hora, p.local, p.fase, p.status,
                   m.nome AS modalidade_nome, ta.nome AS time_a_nome, tb.nome AS time_b_nome
            FROM partida p
            JOIN modalidade m ON m.id = p.modalidade_id
            JOIN time ta ON ta.id = p.time_a_id
            JOIN time tb ON tb.id = p.time_b_id
            """;

    @Override
    public List<Partida> listar() throws SQLException {
        return listar(null, null, null);
    }

    /** Lista com filtros opcionais (null = não filtra): ?modalidadeId=, ?status=, ?data=. */
    public List<Partida> listar(Integer modalidadeId, String status, String data) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_DETALHADO).append(" WHERE 1 = 1");
        List<Object> valores = new ArrayList<>();
        if (modalidadeId != null) {
            sql.append(" AND p.modalidade_id = ?");
            valores.add(modalidadeId);
        }
        if (status != null) {
            sql.append(" AND p.status = ?");
            valores.add(status);
        }
        if (data != null) {
            sql.append(" AND p.data = ?");
            valores.add(data);
        }
        // Partidas sem data vão para o fim da lista.
        sql.append(" ORDER BY (p.data IS NULL), p.data, p.hora, p.id");
        return executarLista(sql.toString(), valores);
    }

    /** Partidas FINALIZADAS da modalidade: matéria-prima da classificação. */
    public List<Partida> listarFinalizadasDaModalidade(int modalidadeId) throws SQLException {
        String sql = SELECT_DETALHADO + " WHERE p.modalidade_id = ? AND p.status = ? ORDER BY p.id";
        List<Object> valores = new ArrayList<>();
        valores.add(modalidadeId);
        valores.add(Partida.FINALIZADA);
        return executarLista(sql, valores);
    }

    @Override
    public Partida buscarPorId(Integer id) throws SQLException {
        String sql = SELECT_DETALHADO + " WHERE p.id = ?";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /** Existe alguma partida (de qualquer status) do time nesta modalidade? */
    public boolean existePartidaDoTimeNaModalidade(int timeId, int modalidadeId) throws SQLException {
        String sql = "SELECT 1 FROM partida WHERE modalidade_id = ? AND (time_a_id = ? OR time_b_id = ?) LIMIT 1";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, modalidadeId);
            ps.setInt(2, timeId);
            ps.setInt(3, timeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public Partida inserir(Partida partida) throws SQLException {
        String sql = "INSERT INTO partida (modalidade_id, time_a_id, time_b_id, placar_a, placar_b, "
                + "data, hora, local, fase, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, partida.getModalidadeId());
            ps.setInt(2, partida.getTimeAId());
            ps.setInt(3, partida.getTimeBId());
            ps.setInt(4, partida.getPlacarA());
            ps.setInt(5, partida.getPlacarB());
            ps.setString(6, partida.getData());
            ps.setString(7, partida.getHora());
            ps.setString(8, partida.getLocal());
            ps.setString(9, partida.getFase());
            ps.setString(10, partida.getStatus());
            ps.executeUpdate();
            partida.setId(Conexao.idGerado(ps));
        }
        return buscarPorId(partida.getId());
    }

    @Override
    public boolean atualizar(Partida partida) throws SQLException {
        String sql = "UPDATE partida SET modalidade_id = ?, time_a_id = ?, time_b_id = ?, placar_a = ?, "
                + "placar_b = ?, data = ?, hora = ?, local = ?, fase = ?, status = ? WHERE id = ?";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, partida.getModalidadeId());
            ps.setInt(2, partida.getTimeAId());
            ps.setInt(3, partida.getTimeBId());
            ps.setInt(4, partida.getPlacarA());
            ps.setInt(5, partida.getPlacarB());
            ps.setString(6, partida.getData());
            ps.setString(7, partida.getHora());
            ps.setString(8, partida.getLocal());
            ps.setString(9, partida.getFase());
            ps.setString(10, partida.getStatus());
            ps.setInt(11, partida.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /** Muda só o status (usado para finalizar). */
    public boolean atualizarStatus(int id, String status) throws SQLException {
        String sql = "UPDATE partida SET status = ? WHERE id = ?";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean remover(Integer id) throws SQLException {
        String sql = "DELETE FROM partida WHERE id = ?";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private List<Partida> executarLista(String sql, List<Object> valores) throws SQLException {
        List<Partida> partidas = new ArrayList<>();
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < valores.size(); i++) {
                ps.setObject(i + 1, valores.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    partidas.add(mapear(rs));
                }
            }
        }
        return partidas;
    }

    private Partida mapear(ResultSet rs) throws SQLException {
        Partida partida = new Partida();
        partida.setId(rs.getInt("id"));
        partida.setModalidadeId(rs.getInt("modalidade_id"));
        partida.setTimeAId(rs.getInt("time_a_id"));
        partida.setTimeBId(rs.getInt("time_b_id"));
        partida.setPlacarA(rs.getInt("placar_a"));
        partida.setPlacarB(rs.getInt("placar_b"));
        partida.setData(rs.getString("data"));
        partida.setHora(rs.getString("hora"));
        partida.setLocal(rs.getString("local"));
        partida.setFase(rs.getString("fase"));
        partida.setStatus(rs.getString("status"));
        partida.setModalidadeNome(rs.getString("modalidade_nome"));
        partida.setTimeANome(rs.getString("time_a_nome"));
        partida.setTimeBNome(rs.getString("time_b_nome"));
        return partida;
    }
}
