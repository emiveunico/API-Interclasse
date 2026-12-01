package com.example.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Conexão com o banco SQLite (arquivo interclasse.db, na pasta do projeto) e criação das tabelas.
 * Cada DAO chama Conexao.abrir() dentro de um try-with-resources, que fecha a conexão sozinho.
 */
public final class Conexao {

    private static final String ARQUIVO_PADRAO = "interclasse.db";
    private static final Object TRAVA = new Object();
    private static volatile boolean bancoPronto = false;

    private Conexao() {
    }

    /** Abre uma conexão nova. Na primeira vez no servidor, cria as tabelas e os dados iniciais. */
    public static Connection abrir() throws SQLException {
        carregarDriver();
        Connection con = DriverManager.getConnection("jdbc:sqlite:" + caminhoDoBanco());
        try {
            try (Statement st = con.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON");    // SQLite só respeita chave estrangeira se pedirmos
                st.execute("PRAGMA busy_timeout = 5000");  // se o banco estiver ocupado, espera até 5 s
            }
            garantirBanco(con);
        } catch (SQLException e) {
            con.close();
            throw e;
        }
        return con;
    }

    /** Devolve o id que o banco gerou no último INSERT feito com RETURN_GENERATED_KEYS. */
    public static int idGerado(PreparedStatement ps) throws SQLException {
        try (ResultSet chaves = ps.getGeneratedKeys()) {
            if (chaves.next()) {
                return chaves.getInt(1);
            }
        }
        throw new SQLException("nao foi possivel obter o id gerado pelo banco");
    }

    private static void carregarDriver() throws SQLException {
        // Dentro do Tomcat o driver nem sempre se registra sozinho; carregar a classe garante.
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("driver SQLite nao encontrado (dependencia sqlite-jdbc do pom.xml)", e);
        }
    }

    /** Por padrão usa interclasse.db; dá para trocar com a variável de ambiente INTERCLASSE_DB. */
    private static String caminhoDoBanco() {
        String variavel = System.getenv("INTERCLASSE_DB");
        if (variavel != null && !variavel.trim().isEmpty()) {
            return variavel.trim();
        }
        return ARQUIVO_PADRAO;
    }

    private static void garantirBanco(Connection con) throws SQLException {
        if (bancoPronto) {
            return;
        }
        synchronized (TRAVA) {
            if (!bancoPronto) {
                criarTabelas(con);
                bancoPronto = true;
            }
        }
    }

    /**
     * Cria todas as tabelas (se ainda não existirem) e insere os dados iniciais.
     * "IF NOT EXISTS" e "INSERT OR IGNORE" deixam o método seguro para rodar várias vezes.
     */
    public static void criarTabelas(Connection con) throws SQLException {
        String[] comandos = {

            // ---------- já existiam na base ----------
            """
            CREATE TABLE IF NOT EXISTS usuario (
                id        INTEGER PRIMARY KEY AUTOINCREMENT,
                nome      TEXT NOT NULL,
                email     TEXT NOT NULL UNIQUE COLLATE NOCASE,
                senha     TEXT NOT NULL,
                tipo      TEXT NOT NULL DEFAULT 'PARTICIPANTE'
                          CHECK (tipo IN ('PARTICIPANTE', 'ORGANIZADOR')),
                criado_em TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS chave_mestra (
                chave TEXT PRIMARY KEY
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS time (
                id          INTEGER PRIMARY KEY AUTOINCREMENT,
                nome        TEXT NOT NULL,
                cor         TEXT,
                responsavel TEXT,
                contato     TEXT,
                criado_em   TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
            )
            """,

            // ---------- Atividade 1: tabelas novas ----------
            """
            CREATE TABLE IF NOT EXISTS turma (
                id    INTEGER PRIMARY KEY AUTOINCREMENT,
                nome  TEXT NOT NULL,
                curso TEXT NOT NULL,
                ano   INTEGER NOT NULL
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS modalidade (
                id    INTEGER PRIMARY KEY AUTOINCREMENT,
                nome  TEXT NOT NULL UNIQUE COLLATE NOCASE,
                ativo INTEGER NOT NULL DEFAULT 1 CHECK (ativo IN (0, 1))
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS inscricao (
                id             INTEGER PRIMARY KEY AUTOINCREMENT,
                time_id        INTEGER NOT NULL,
                modalidade_id  INTEGER NOT NULL,
                data_inscricao TEXT NOT NULL DEFAULT (date('now')),
                status         TEXT NOT NULL DEFAULT 'PENDENTE'
                               CHECK (status IN ('PENDENTE', 'CONFIRMADA', 'NEGADA')),
                FOREIGN KEY (time_id)       REFERENCES time (id),
                FOREIGN KEY (modalidade_id) REFERENCES modalidade (id)
            )
            """,
            // Regra 5.1 garantida pelo próprio banco: um time só pode ter UMA inscrição "ativa" (não negada).
            """
            CREATE UNIQUE INDEX IF NOT EXISTS ux_inscricao_time_ativa
                ON inscricao (time_id) WHERE status <> 'NEGADA'
            """,
            """
            CREATE TABLE IF NOT EXISTS partida (
                id            INTEGER PRIMARY KEY AUTOINCREMENT,
                modalidade_id INTEGER NOT NULL,
                time_a_id     INTEGER NOT NULL,
                time_b_id     INTEGER NOT NULL,
                placar_a      INTEGER NOT NULL DEFAULT 0 CHECK (placar_a >= 0),
                placar_b      INTEGER NOT NULL DEFAULT 0 CHECK (placar_b >= 0),
                data          TEXT,
                hora          TEXT,
                local         TEXT,
                fase          TEXT NOT NULL DEFAULT 'AVULSO'
                              CHECK (fase IN ('AVULSO', 'GRUPOS', 'QUARTAS', 'SEMI', 'FINAL')),
                status        TEXT NOT NULL DEFAULT 'AGENDADA'
                              CHECK (status IN ('AGENDADA', 'EM_ANDAMENTO', 'FINALIZADA', 'CANCELADA')),
                CHECK (time_a_id <> time_b_id),
                FOREIGN KEY (modalidade_id) REFERENCES modalidade (id),
                FOREIGN KEY (time_a_id)     REFERENCES time (id),
                FOREIGN KEY (time_b_id)     REFERENCES time (id)
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS configuracao (
                chave TEXT PRIMARY KEY,
                valor TEXT NOT NULL
            )
            """,

            // ---------- dados iniciais ----------
            """
            INSERT OR IGNORE INTO configuracao (chave, valor) VALUES
                ('PONTOS_VITORIA', '3'),
                ('PONTOS_EMPATE',  '1'),
                ('PONTOS_DERROTA', '0'),
                ('PERMITE_EMPATE', '1')
            """,
            "INSERT OR IGNORE INTO chave_mestra (chave) VALUES ('ETEC-INTERCLASSE-2026')"
        };

        try (Statement st = con.createStatement()) {
            for (String comando : comandos) {
                st.execute(comando);   // um comando por vez: o driver SQLite não executa vários de uma vez
            }
        }
    }
}
