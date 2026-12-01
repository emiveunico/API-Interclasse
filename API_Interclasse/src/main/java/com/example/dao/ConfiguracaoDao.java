package com.example.dao;

import com.example.model.Configuracao;
import com.example.model.RegrasPontuacao;
import com.example.util.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Acesso ao banco para a tabela "configuracao" (a chave primária é texto, por isso Dao<..., String>). */
public class ConfiguracaoDao implements Dao<Configuracao, String> {

    @Override
    public List<Configuracao> listar() throws SQLException {
        String sql = "SELECT chave, valor FROM configuracao ORDER BY chave";
        List<Configuracao> configuracoes = new ArrayList<>();
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                configuracoes.add(mapear(rs));
            }
        }
        return configuracoes;
    }

    @Override
    public Configuracao buscarPorId(String chave) throws SQLException {
        String sql = "SELECT chave, valor FROM configuracao WHERE chave = ?";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, chave);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    @Override
    public Configuracao inserir(Configuracao configuracao) throws SQLException {
        String sql = "INSERT INTO configuracao (chave, valor) VALUES (?, ?)";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, configuracao.getChave());
            ps.setString(2, configuracao.getValor());
            ps.executeUpdate();
        }
        return buscarPorId(configuracao.getChave());
    }

    @Override
    public boolean atualizar(Configuracao configuracao) throws SQLException {
        String sql = "UPDATE configuracao SET valor = ? WHERE chave = ?";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, configuracao.getValor());
            ps.setString(2, configuracao.getChave());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean remover(String chave) throws SQLException {
        String sql = "DELETE FROM configuracao WHERE chave = ?";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, chave);
            return ps.executeUpdate() > 0;
        }
    }

    /** Lê a tabela e devolve as regras já como números. Valor ausente ou inválido usa o padrão do README. */
    public RegrasPontuacao carregarRegras() throws SQLException {
        Map<String, String> valores = new HashMap<>();
        for (Configuracao configuracao : listar()) {
            valores.put(configuracao.getChave(), configuracao.getValor());
        }
        RegrasPontuacao padrao = RegrasPontuacao.padrao();
        return new RegrasPontuacao(
                inteiro(valores.get(Configuracao.PONTOS_VITORIA), padrao.getPontosVitoria()),
                inteiro(valores.get(Configuracao.PONTOS_EMPATE), padrao.getPontosEmpate()),
                inteiro(valores.get(Configuracao.PONTOS_DERROTA), padrao.getPontosDerrota()),
                inteiro(valores.get(Configuracao.PERMITE_EMPATE), 1) != 0);
    }

    private int inteiro(String texto, int padrao) {
        if (texto == null) {
            return padrao;
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            return padrao;
        }
    }

    private Configuracao mapear(ResultSet rs) throws SQLException {
        return new Configuracao(rs.getString("chave"), rs.getString("valor"));
    }
}
