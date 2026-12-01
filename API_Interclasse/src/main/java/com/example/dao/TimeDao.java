package com.example.dao;

import com.example.model.Inscricao;
import com.example.model.Time;
import com.example.util.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Acesso ao banco para a tabela "time". */
public class TimeDao implements Dao<Time, Integer> {

    @Override
    public List<Time> listar() throws SQLException {
        String sql = "SELECT id, nome, cor, responsavel, contato, criado_em FROM time ORDER BY id";
        List<Time> times = new ArrayList<>();
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                times.add(mapear(rs));
            }
        }
        return times;
    }

    @Override
    public Time buscarPorId(Integer id) throws SQLException {
        String sql = "SELECT id, nome, cor, responsavel, contato, criado_em FROM time WHERE id = ?";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    @Override
    public Time inserir(Time time) throws SQLException {
        String sql = "INSERT INTO time (nome, cor, responsavel, contato) VALUES (?, ?, ?, ?)";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, time.getNome());
            ps.setString(2, time.getCor());
            ps.setString(3, time.getResponsavel());
            ps.setString(4, time.getContato());
            ps.executeUpdate();
            time.setId(Conexao.idGerado(ps));
        }
        return buscarPorId(time.getId());
    }

    @Override
    public boolean atualizar(Time time) throws SQLException {
        String sql = "UPDATE time SET nome = ?, cor = ?, responsavel = ?, contato = ? WHERE id = ?";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, time.getNome());
            ps.setString(2, time.getCor());
            ps.setString(3, time.getResponsavel());
            ps.setString(4, time.getContato());
            ps.setInt(5, time.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean remover(Integer id) throws SQLException {
        String sql = "DELETE FROM time WHERE id = ?";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** Times com inscrição CONFIRMADA na modalidade (os que aparecem na classificação). */
    public List<Time> listarConfirmadosNaModalidade(int modalidadeId) throws SQLException {
        String sql = "SELECT t.id, t.nome, t.cor, t.responsavel, t.contato, t.criado_em FROM time t "
                + "JOIN inscricao i ON i.time_id = t.id "
                + "WHERE i.modalidade_id = ? AND i.status = ? ORDER BY t.nome, t.id";
        List<Time> times = new ArrayList<>();
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, modalidadeId);
            ps.setString(2, Inscricao.CONFIRMADA);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    times.add(mapear(rs));
                }
            }
        }
        return times;
    }

    private Time mapear(ResultSet rs) throws SQLException {
        Time time = new Time();
        time.setId(rs.getInt("id"));
        time.setNome(rs.getString("nome"));
        time.setCor(rs.getString("cor"));
        time.setResponsavel(rs.getString("responsavel"));
        time.setContato(rs.getString("contato"));
        time.setCriadoEm(rs.getString("criado_em"));
        return time;
    }
}
