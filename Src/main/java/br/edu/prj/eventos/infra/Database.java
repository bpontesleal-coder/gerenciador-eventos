package br.edu.prj.eventos.infra;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Responsável por abrir conexoes com o SQLite e criar as tabelas.
 *
 * Local do banco (em ordem de prioridade):
 * 1. propriedade de sistema "ge.db" (usada pelos testes, ex.: -Dge.db=target/teste.db);
 * 2. pasta do usuário: ~/.gerenciador-eventos/eventos.db (funciona no instalador,
 *    sem depender de caminhos da maquina de desenvolvimento).
 */
public class Database {

    private final String url;

    public Database(String caminhoArquivo) {
        Path caminho = Paths.get(caminhoArquivo).toAbsolutePath();
        try {
            if (caminho.getParent() != null) {
                Files.createDirectories(caminho.getParent());
            }
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível criar a pasta do banco: " + caminho.getParent(), e);
        }
        this.url = "jdbc:sqlite:" + caminho;
        criarTabelas();
    }

    /** Banco padrão da aplicação. */
    public static Database padrao() {
        String caminho = System.getProperty("ge.db");
        if (caminho == null || caminho.isBlank()) {
            caminho = Paths.get(System.getProperty("user.home"), ".gerenciador-eventos", "eventos.db").toString();
        }
        return new Database(caminho);
    }

    public Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(url);
        try (Statement st = conn.createStatement()) {
            // Liga a verificacao de chaves estrangeiras (no SQLite vem desligada)
            st.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    public String getUrl() {
        return url;
    }

    /**
     * Executa um script SQL que faz parte da própria aplicação (pasta resources), em uma transação.
     * Usado para inicializar a base de demonstração. Nunca recebe texto vindo do usuário.
     */
    public void executarScript(String recurso) {
        String script;
        try (InputStream in = Database.class.getResourceAsStream(recurso)) {
            if (in == null) {
                throw new IllegalStateException("Script não encontrado: " + recurso);
            }
            script = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao ler o script " + recurso, e);
        }
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            conn.setAutoCommit(false);
            for (String comando : comandosDoScript(script)) {
                st.execute(comando);
            }
            conn.commit();
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao executar o script " + recurso + ": " + e.getMessage(), e);
        }
    }

    /** Remove comentários "--" e separa os comandos por ";" (os scripts não usam ";" dentro de textos). */
    private static List<String> comandosDoScript(String script) {
        StringBuilder semComentarios = new StringBuilder();
        for (String linha : script.split("\\R")) {
            if (!linha.trim().startsWith("--")) {
                semComentarios.append(linha).append('\n');
            }
        }
        List<String> comandos = new ArrayList<>();
        for (String comando : semComentarios.toString().split(";")) {
            if (!comando.isBlank()) {
                comandos.add(comando.trim());
            }
        }
        return comandos;
    }

    private void criarTabelas() {
        String[] ddl = {
            """
            CREATE TABLE IF NOT EXISTS usuarios (
                id          INTEGER PRIMARY KEY AUTOINCREMENT,
                nome        TEXT    NOT NULL,
                login       TEXT    NOT NULL UNIQUE COLLATE NOCASE,
                senha_hash  TEXT    NOT NULL,
                salt        TEXT    NOT NULL,
                perfil      TEXT    NOT NULL CHECK (perfil IN ('ADMINISTRADOR','AUTOR','VISUALIZADOR')),
                ativo       INTEGER NOT NULL DEFAULT 1
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS eventos (
                id          INTEGER PRIMARY KEY AUTOINCREMENT,
                nome        TEXT    NOT NULL,
                data        TEXT    NOT NULL,
                local       TEXT    NOT NULL,
                descricao   TEXT,
                autor_id    INTEGER NOT NULL REFERENCES usuarios(id)
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS midias (
                id            INTEGER PRIMARY KEY AUTOINCREMENT,
                evento_id     INTEGER NOT NULL REFERENCES eventos(id) ON DELETE CASCADE,
                tipo          TEXT    NOT NULL CHECK (tipo IN ('IMAGEM','VIDEO')),
                nome_arquivo  TEXT    NOT NULL,
                mime_type     TEXT    NOT NULL,
                tamanho       INTEGER NOT NULL,
                data_inclusao TEXT    NOT NULL,
                conteudo      BLOB    NOT NULL
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS compartilhamentos (
                id              INTEGER PRIMARY KEY AUTOINCREMENT,
                evento_id       INTEGER NOT NULL REFERENCES eventos(id) ON DELETE CASCADE,
                visualizador_id INTEGER NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
                data_compartilhamento TEXT NOT NULL,
                UNIQUE (evento_id, visualizador_id)
            )
            """,
            "CREATE INDEX IF NOT EXISTS idx_eventos_autor ON eventos(autor_id)",
            "CREATE INDEX IF NOT EXISTS idx_midias_evento ON midias(evento_id)",
            "CREATE INDEX IF NOT EXISTS idx_comp_visualizador ON compartilhamentos(visualizador_id)"
        };
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            for (String sql : ddl) {
                st.execute(sql);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao criar as tabelas do banco: " + e.getMessage(), e);
        }
    }
}
