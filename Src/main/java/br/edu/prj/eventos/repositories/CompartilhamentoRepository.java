package br.edu.prj.eventos.repositories;

import br.edu.prj.eventos.entities.Compartilhamento;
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

/** Acesso à tabela "compartilhamentos". */
public class CompartilhamentoRepository {

    private static final String INSERIR =
            "INSERT INTO compartilhamentos (evento_id, visualizador_id, data_compartilhamento) VALUES (?, ?, ?)";
    private static final String EXISTE =
            "SELECT COUNT(*) FROM compartilhamentos WHERE evento_id = ? AND visualizador_id = ?";
    private static final String LISTAR_POR_EVENTO = """
            SELECT c.*, u.nome, u.login
              FROM compartilhamentos c JOIN usuarios u ON u.id = c.visualizador_id
             WHERE c.evento_id = ?
             ORDER BY u.nome COLLATE NOCASE
            """;
    private static final String EXCLUIR =
            "DELETE FROM compartilhamentos WHERE evento_id = ? AND visualizador_id = ?";

    private final Database db;

    public CompartilhamentoRepository(Database db) {
        this.db = db;
    }

    public Compartilhamento inserir(Compartilhamento comp) {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(INSERIR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, comp.getEventoId());
            ps.setLong(2, comp.getVisualizadorId());
            ps.setString(3, comp.getDataCompartilhamento().toString());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    comp.setId(rs.getLong(1));
                }
            }
            return comp;
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao gravar compartilhamento", e);
        }
    }

    public boolean existe(long eventoId, long visualizadorId) {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(EXISTE)) {
            ps.setLong(1, eventoId);
            ps.setLong(2, visualizadorId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao verificar compartilhamento", e);
        }
    }

    public List<Compartilhamento> listarPorEvento(long eventoId) {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(LISTAR_POR_EVENTO)) {
            ps.setLong(1, eventoId);
            List<Compartilhamento> lista = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Compartilhamento comp = new Compartilhamento();
                    comp.setId(rs.getLong("id"));
                    comp.setEventoId(rs.getLong("evento_id"));
                    comp.setVisualizadorId(rs.getLong("visualizador_id"));
                    comp.setVisualizadorNome(rs.getString("nome"));
                    comp.setVisualizadorLogin(rs.getString("login"));
                    comp.setDataCompartilhamento(LocalDateTime.parse(rs.getString("data_compartilhamento")));
                    lista.add(comp);
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao listar compartilhamentos", e);
        }
    }

    public void excluir(long eventoId, long visualizadorId) {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(EXCLUIR)) {
            ps.setLong(1, eventoId);
            ps.setLong(2, visualizadorId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao revogar compartilhamento", e);
        }
    }
}
