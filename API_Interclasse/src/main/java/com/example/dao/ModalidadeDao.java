package com.example.dao;

import com.example.model.Modalidade;
import com.example.util.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Acesso ao banco para a tabela "modalidade". */
public class ModalidadeDao implements Dao<Modalidade, Integer> {

    @Override
    public List<Modalidade> listar() throws SQLException {
        String sql = "SELECT id, nome, ativo FROM modalidade ORDER BY id";
        List<Modalidade> modalidades = new ArrayList<>();
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                modalidades.add(mapear(rs));
            }
        }
        return modalidades;
    }

    @Override
    public Modalidade buscarPorId(Integer id) throws SQLException {
        String sql = "SELECT id, nome, ativo FROM modalidade WHERE id = ?";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /** Procura pelo nome (a coluna ignora maiúsculas/minúsculas). Devolve null se não existir. */
    public Modalidade buscarPorNome(String nome) throws SQLException {
        String sql = "SELECT id, nome, ativo FROM modalidade WHERE nome = ?";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nome);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    @Override
    public Modalidade inserir(Modalidade modalidade) throws SQLException {
        String sql = "INSERT INTO modalidade (nome, ativo) VALUES (?, ?)";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, modalidade.getNome());
            ps.setInt(2, modalidade.getAtivo());
            ps.executeUpdate();
            modalidade.setId(Conexao.idGerado(ps));
        }
        return buscarPorId(modalidade.getId());
    }

    @Override
    public boolean atualizar(Modalidade modalidade) throws SQLException {
        String sql = "UPDATE modalidade SET nome = ?, ativo = ? WHERE id = ?";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, modalidade.getNome());
            ps.setInt(2, modalidade.getAtivo());
            ps.setInt(3, modalidade.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean remover(Integer id) throws SQLException {
        String sql = "DELETE FROM modalidade WHERE id = ?";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Modalidade mapear(ResultSet rs) throws SQLException {
        Modalidade modalidade = new Modalidade();
        modalidade.setId(rs.getInt("id"));
        modalidade.setNome(rs.getString("nome"));
        modalidade.setAtivo(rs.getInt("ativo"));
        return modalidade;
    }
}
