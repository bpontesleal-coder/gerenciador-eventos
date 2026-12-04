package br.edu.prj.eventos.repositories;

import br.edu.prj.eventos.entities.Evento;
import br.edu.prj.eventos.entities.FiltroEvento;
import br.edu.prj.eventos.infra.DataAccessException;
import br.edu.prj.eventos.infra.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Acesso à tabela "eventos". As consultas com filtros usam texto SQL FIXO:
 * cada filtro é uma condição "(? IS NULL OR ...)" que fica desligada quando o parâmetro é nulo,
 * e a ordenação é escolhida por parâmetro dentro de um CASE. Nada digitado vira SQL.
 */
public class EventoRepository {

    private static final String INSERIR =
            "INSERT INTO eventos (nome, data, local, descricao, autor_id) VALUES (?, ?, ?, ?, ?)";
    private static final String ATUALIZAR =
            "UPDATE eventos SET nome = ?, data = ?, local = ?, descricao = ? WHERE id = ?";
    private static final String EXCLUIR = "DELETE FROM eventos WHERE id = ?";
    private static final String POR_ID = """
            SELECT e.*, u.nome AS autor_nome
              FROM eventos e JOIN usuarios u ON u.id = e.autor_id
             WHERE e.id = ?
            """;
    private static final String EXISTE_DUPLICADO =
            "SELECT COUNT(*) FROM eventos WHERE autor_id = ? AND nome = ? AND data = ? AND local = ?";

    /** Eventos do autor. Parâmetro 1 = autor; demais = filtros (ver {@link #preencherFiltros}). */
    private static final String LISTAR_DO_AUTOR = """
            SELECT e.*, u.nome AS autor_nome
              FROM eventos e JOIN usuarios u ON u.id = e.autor_id
             WHERE e.autor_id = ?
               AND (? IS NULL OR e.nome LIKE ? ESCAPE '\\')
               AND (? IS NULL OR e.local LIKE ? ESCAPE '\\')
               AND (? IS NULL OR u.nome LIKE ? ESCAPE '\\')
               AND (? IS NULL OR e.data >= ?)
               AND (? IS NULL OR e.data <= ?)
             ORDER BY CASE WHEN ? = 'NOME' THEN e.nome END COLLATE NOCASE,
                      CASE WHEN ? = 'LOCAL' THEN e.local END COLLATE NOCASE,
                      e.data DESC, e.nome COLLATE NOCASE
            """;

    /** Eventos compartilhados com o visualizador. Parâmetro 1 = visualizador; demais = filtros. */
    private static final String LISTAR_COMPARTILHADOS = """
            SELECT e.*, u.nome AS autor_nome
              FROM eventos e
              JOIN usuarios u ON u.id = e.autor_id
              JOIN compartilhamentos c ON c.evento_id = e.id
             WHERE c.visualizador_id = ?
               AND (? IS NULL OR e.nome LIKE ? ESCAPE '\\')
               AND (? IS NULL OR e.local LIKE ? ESCAPE '\\')
               AND (? IS NULL OR u.nome LIKE ? ESCAPE '\\')
               AND (? IS NULL OR e.data >= ?)
               AND (? IS NULL OR e.data <= ?)
             ORDER BY CASE WHEN ? = 'NOME' THEN e.nome END COLLATE NOCASE,
                      CASE WHEN ? = 'LOCAL' THEN e.local END COLLATE NOCASE,
                      e.data DESC, e.nome COLLATE NOCASE
            """;

    private final Database db;

    public EventoRepository(Database db) {
        this.db = db;
    }

    public Evento inserir(Evento e) {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(INSERIR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, e.getNome());
            ps.setString(2, e.getData().toString());
            ps.setString(3, e.getLocal());
            ps.setString(4, e.getDescricao());
            ps.setLong(5, e.getAutorId());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    e.setId(rs.getLong(1));
                }
            }
            return e;
        } catch (SQLException ex) {
            throw new DataAccessException("Erro ao inserir evento", ex);
        }
    }

    public void atualizar(Evento e) {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(ATUALIZAR)) {
            ps.setString(1, e.getNome());
            ps.setString(2, e.getData().toString());
            ps.setString(3, e.getLocal());
            ps.setString(4, e.getDescricao());
            ps.setLong(5, e.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Erro ao atualizar evento", ex);
        }
    }

    /** Mídias e compartilhamentos do evento são apagados junto (ON DELETE CASCADE). */
    public void excluir(long id) {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(EXCLUIR)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Erro ao excluir evento", ex);
        }
    }

    public Optional<Evento> buscarPorId(long id) {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(POR_ID)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Erro ao buscar evento", ex);
        }
    }

    public List<Evento> listarPorAutor(long autorId, FiltroEvento filtro) {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(LISTAR_DO_AUTOR)) {
            return executarListagem(ps, autorId, filtro);
        } catch (SQLException ex) {
            throw new DataAccessException("Erro ao listar eventos do autor", ex);
        }
    }

    public List<Evento> listarCompartilhadosCom(long visualizadorId, FiltroEvento filtro) {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(LISTAR_COMPARTILHADOS)) {
            return executarListagem(ps, visualizadorId, filtro);
        } catch (SQLException ex) {
            throw new DataAccessException("Erro ao listar eventos compartilhados", ex);
        }
    }

    public boolean existeDuplicado(long autorId, String nome, LocalDate data, String local) {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(EXISTE_DUPLICADO)) {
            ps.setLong(1, autorId);
            ps.setString(2, nome);
            ps.setString(3, data.toString());
            ps.setString(4, local);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Erro ao verificar evento", ex);
        }
    }

    /** Preenche os parâmetros (usuário + filtros) e executa uma das consultas de listagem. */
    private List<Evento> executarListagem(PreparedStatement ps, long usuarioId, FiltroEvento filtro)
            throws SQLException {
        ps.setLong(1, usuarioId);
        preencherFiltros(ps, filtro == null ? new FiltroEvento() : filtro);
        List<Evento> lista = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    /** Preenche os parâmetros 2 a 13 das consultas de listagem (cada filtro aparece duas vezes). */
    private static void preencherFiltros(PreparedStatement ps, FiltroEvento f) throws SQLException {
        String nome = Sql.contem(f.getNome());
        String local = Sql.contem(f.getLocal());
        String autor = Sql.contem(f.getAutor());
        String inicio = f.getDataInicio() == null ? null : f.getDataInicio().toString();
        String fim = f.getDataFim() == null ? null : f.getDataFim().toString();
        String[] valores = {nome, nome, local, local, autor, autor, inicio, inicio, fim, fim};
        for (int i = 0; i < valores.length; i++) {
            ps.setString(i + 2, valores[i]);
        }
        ps.setString(12, f.getOrdenacao().name());
        ps.setString(13, f.getOrdenacao().name());
    }

    private Evento mapear(ResultSet rs) throws SQLException {
        Evento e = new Evento();
        e.setId(rs.getLong("id"));
        e.setNome(rs.getString("nome"));
        e.setData(LocalDate.parse(rs.getString("data")));
        e.setLocal(rs.getString("local"));
        e.setDescricao(rs.getString("descricao"));
        e.setAutorId(rs.getLong("autor_id"));
        e.setAutorNome(rs.getString("autor_nome"));
        return e;
    }
}
