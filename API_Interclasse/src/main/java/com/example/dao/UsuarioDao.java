package com.example.dao;

import com.example.model.Usuario;
import com.example.util.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Acesso ao banco para usuários e chaves mestras (login e cadastro). */
public class UsuarioDao {

    public Usuario buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, nome, email, senha, tipo, criado_em FROM usuario WHERE id = ?";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /** Procura pelo e-mail (sem diferenciar maiúsculas). Devolve null se não existir. */
    public Usuario buscarPorEmail(String email) throws SQLException {
        String sql = "SELECT id, nome, email, senha, tipo, criado_em FROM usuario WHERE email = ?";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /** Salva o usuário. A senha já deve chegar como HASH (veja SenhaUtil). */
    public Usuario inserir(Usuario usuario) throws SQLException {
        String sql = "INSERT INTO usuario (nome, email, senha, tipo) VALUES (?, ?, ?, ?)";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, usuario.getNome());
            ps.setString(2, usuario.getEmail());
            ps.setString(3, usuario.getSenha());
            ps.setString(4, usuario.getTipo());
            ps.executeUpdate();
            usuario.setId(Conexao.idGerado(ps));
        }
        return buscarPorId(usuario.getId());
    }

    public boolean chaveMestraValida(String chave) throws SQLException {
        String sql = "SELECT 1 FROM chave_mestra WHERE chave = ?";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, chave);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Cadastra uma nova chave mestra (se ela já existir, não faz nada). */
    public void cadastrarChave(String chave) throws SQLException {
        String sql = "INSERT OR IGNORE INTO chave_mestra (chave) VALUES (?)";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, chave);
            ps.executeUpdate();
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setId(rs.getInt("id"));
        usuario.setNome(rs.getString("nome"));
        usuario.setEmail(rs.getString("email"));
        usuario.setSenha(rs.getString("senha"));
        usuario.setTipo(rs.getString("tipo"));
        usuario.setCriadoEm(rs.getString("criado_em"));
        return usuario;
    }
}
