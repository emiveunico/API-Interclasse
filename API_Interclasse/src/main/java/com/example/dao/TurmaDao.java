package com.example.dao;

import com.example.model.Turma;
import com.example.util.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Acesso ao banco para a tabela "turma". */
public class TurmaDao implements Dao<Turma, Integer> {

    @Override
    public List<Turma> listar() throws SQLException {
        String sql = "SELECT id, nome, curso, ano FROM turma ORDER BY id";
        List<Turma> turmas = new ArrayList<>();
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                turmas.add(mapear(rs));
            }
        }
        return turmas;
    }

    @Override
    public Turma buscarPorId(Integer id) throws SQLException {
        String sql = "SELECT id, nome, curso, ano FROM turma WHERE id = ?";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    @Override
    public Turma inserir(Turma turma) throws SQLException {
        String sql = "INSERT INTO turma (nome, curso, ano) VALUES (?, ?, ?)";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, turma.getNome());
            ps.setString(2, turma.getCurso());
            ps.setInt(3, turma.getAno());
            ps.executeUpdate();
            turma.setId(Conexao.idGerado(ps));
        }
        return buscarPorId(turma.getId());
    }

    @Override
    public boolean atualizar(Turma turma) throws SQLException {
        String sql = "UPDATE turma SET nome = ?, curso = ?, ano = ? WHERE id = ?";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, turma.getNome());
            ps.setString(2, turma.getCurso());
            ps.setInt(3, turma.getAno());
            ps.setInt(4, turma.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean remover(Integer id) throws SQLException {
        String sql = "DELETE FROM turma WHERE id = ?";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Turma mapear(ResultSet rs) throws SQLException {
        Turma turma = new Turma();
        turma.setId(rs.getInt("id"));
        turma.setNome(rs.getString("nome"));
        turma.setCurso(rs.getString("curso"));
        turma.setAno(rs.getInt("ano"));
        return turma;
    }
}
