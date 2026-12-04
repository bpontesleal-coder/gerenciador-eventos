package br.edu.prj.eventos.repositories;

import br.edu.prj.eventos.entities.Midia;
import br.edu.prj.eventos.entities.TipoMidia;
import br.edu.prj.eventos.infra.DataAccessException;
import br.edu.prj.eventos.infra.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Acesso à tabela "midias". O conteúdo do arquivo fica na coluna BLOB "conteudo". */
public class MidiaRepository {

    private static final String INSERIR = """
            INSERT INTO midias (evento_id, tipo, nome_arquivo, mime_type, tamanho, data_inclusao, conteudo)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
    /** Lista só os metadados (sem a coluna BLOB). Tipo nulo = todos os tipos. */
    private static final String LISTAR_POR_EVENTO = """
            SELECT id, evento_id, tipo, nome_arquivo, mime_type, tamanho, data_inclusao
              FROM midias
             WHERE evento_id = ? AND (? IS NULL OR tipo = ?)
             ORDER BY id
            """;
    private static final String POR_ID_COM_CONTEUDO = "SELECT * FROM midias WHERE id = ?";
    private static final String EXCLUIR = "DELETE FROM midias WHERE id = ?";

    private final Database db;

    public MidiaRepository(Database db) {
        this.db = db;
    }

    public Midia inserir(Midia m) {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(INSERIR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, m.getEventoId());
            ps.setString(2, m.getTipo().name());
            ps.setString(3, m.getNomeArquivo());
            ps.setString(4, m.getMimeType());
            ps.setLong(5, m.getTamanho());
            ps.setString(6, m.getDataInclusao().toString());
            ps.setBytes(7, m.getConteudo());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    m.setId(rs.getLong(1));
                }
            }
            return m;
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao gravar mídia", e);
        }
    }

    /** Lista apenas os metadados (sem os bytes), para não pesar a tela. */
    public List<Midia> listarPorEvento(long eventoId, TipoMidia tipo) {
        String nomeTipo = tipo == null ? null : tipo.name();
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(LISTAR_POR_EVENTO)) {
            ps.setLong(1, eventoId);
            ps.setString(2, nomeTipo);
            ps.setString(3, nomeTipo);
            List<Midia> lista = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs, false));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao listar mídias", e);
        }
    }

    /** Busca a mídia completa, incluindo os bytes do arquivo. */
    public Optional<Midia> buscarComConteudo(long id) {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(POR_ID_COM_CONTEUDO)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs, true)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao buscar mídia", e);
        }
    }

    public void excluir(long id) {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(EXCLUIR)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao excluir mídia", e);
        }
    }

    private Midia mapear(ResultSet rs, boolean comConteudo) throws SQLException {
        Midia m = new Midia();
        m.setId(rs.getLong("id"));
        m.setEventoId(rs.getLong("evento_id"));
        m.setTipo(TipoMidia.valueOf(rs.getString("tipo")));
        m.setNomeArquivo(rs.getString("nome_arquivo"));
        m.setMimeType(rs.getString("mime_type"));
        m.setTamanho(rs.getLong("tamanho"));
        m.setDataInclusao(LocalDateTime.parse(rs.getString("data_inclusao")));
        if (comConteudo) {
            m.setConteudo(rs.getBytes("conteudo"));
        }
        return m;
    }
}
