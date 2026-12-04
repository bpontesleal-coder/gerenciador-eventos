package br.edu.prj.eventos.repositories;

import br.edu.prj.eventos.entities.Perfil;
import br.edu.prj.eventos.entities.Usuario;
import br.edu.prj.eventos.infra.DataAccessException;
import br.edu.prj.eventos.infra.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Acesso à tabela "usuarios". Todo SQL é fixo e usa parâmetros "?" (PreparedStatement). */
public class UsuarioRepository {

    private static final String INSERIR =
            "INSERT INTO usuarios (nome, login, senha_hash, salt, perfil, ativo) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String ATUALIZAR =
            "UPDATE usuarios SET nome = ?, login = ?, perfil = ?, ativo = ? WHERE id = ?";
    private static final String ATUALIZAR_SENHA =
            "UPDATE usuarios SET senha_hash = ?, salt = ? WHERE id = ?";
    private static final String EXCLUIR = "DELETE FROM usuarios WHERE id = ?";
    private static final String POR_ID = "SELECT * FROM usuarios WHERE id = ?";
    private static final String POR_LOGIN = "SELECT * FROM usuarios WHERE login = ?";
    private static final String EXISTE_LOGIN = "SELECT COUNT(*) FROM usuarios WHERE login = ? AND id <> ?";
    private static final String LISTAR = """
            SELECT * FROM usuarios
             WHERE (? IS NULL OR nome LIKE ? ESCAPE '\\')
               AND (? IS NULL OR login LIKE ? ESCAPE '\\')
               AND (? IS NULL OR perfil = ?)
             ORDER BY nome COLLATE NOCASE
            """;
    private static final String CONTAR_EVENTOS = "SELECT COUNT(*) FROM eventos WHERE autor_id = ?";
    private static final String CONTAR_ADMINS_ATIVOS =
            "SELECT COUNT(*) FROM usuarios WHERE perfil = 'ADMINISTRADOR' AND ativo = 1";
    private static final String CONTAR = "SELECT COUNT(*) FROM usuarios";

    private final Database db;

    public UsuarioRepository(Database db) {
        this.db = db;
    }

    public Usuario inserir(Usuario u) {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(INSERIR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNome());
            ps.setString(2, u.getLogin());
            ps.setString(3, u.getSenhaHash());
            ps.setString(4, u.getSalt());
            ps.setString(5, u.getPerfil().name());
            ps.setInt(6, u.isAtivo() ? 1 : 0);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    u.setId(rs.getLong(1));
                }
            }
            return u;
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao inserir usuário", e);
        }
    }

    public void atualizar(Usuario u) {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(ATUALIZAR)) {
            ps.setString(1, u.getNome());
            ps.setString(2, u.getLogin());
            ps.setString(3, u.getPerfil().name());
            ps.setInt(4, u.isAtivo() ? 1 : 0);
            ps.setLong(5, u.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao atualizar usuário", e);
        }
    }

    public void atualizarSenha(long id, String hash, String salt) {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(ATUALIZAR_SENHA)) {
            ps.setString(1, hash);
            ps.setString(2, salt);
            ps.setLong(3, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao atualizar senha", e);
        }
    }

    public void excluir(long id) {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(EXCLUIR)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao excluir usuário", e);
        }
    }

    public Optional<Usuario> buscarPorId(long id) {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(POR_ID)) {
            ps.setLong(1, id);
            return primeiro(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao buscar usuário", e);
        }
    }

    public Optional<Usuario> buscarPorLogin(String login) {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(POR_LOGIN)) {
            ps.setString(1, login);
            return primeiro(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao buscar usuário", e);
        }
    }

    /** Verifica se o login já existe em outro usuário (na edição, ignora o próprio id). */
    public boolean existeLogin(String login, Long ignorarId) {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(EXISTE_LOGIN)) {
            ps.setString(1, login);
            ps.setLong(2, ignorarId == null ? -1 : ignorarId);
            return contar(ps) > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao verificar login", e);
        }
    }

    /** Lista usuários; filtros nulos ou vazios são ignorados. */
    public List<Usuario> listar(String nome, String login, Perfil perfil) {
        String padraoNome = Sql.contem(nome);
        String padraoLogin = Sql.contem(login);
        String nomePerfil = perfil == null ? null : perfil.name();
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(LISTAR)) {
            ps.setString(1, padraoNome);
            ps.setString(2, padraoNome);
            ps.setString(3, padraoLogin);
            ps.setString(4, padraoLogin);
            ps.setString(5, nomePerfil);
            ps.setString(6, nomePerfil);
            List<Usuario> lista = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao listar usuários", e);
        }
    }

    public int contarEventosDoAutor(long autorId) {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(CONTAR_EVENTOS)) {
            ps.setLong(1, autorId);
            return contar(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao contar eventos", e);
        }
    }

    public int contarAdministradoresAtivos() {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(CONTAR_ADMINS_ATIVOS)) {
            return contar(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao contar administradores", e);
        }
    }

    public int contar() {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(CONTAR)) {
            return contar(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao contar usuários", e);
        }
    }

    private int contar(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Optional<Usuario> primeiro(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getLong("id"));
        u.setNome(rs.getString("nome"));
        u.setLogin(rs.getString("login"));
        u.setSenhaHash(rs.getString("senha_hash"));
        u.setSalt(rs.getString("salt"));
        u.setPerfil(Perfil.valueOf(rs.getString("perfil")));
        u.setAtivo(rs.getInt("ativo") == 1);
        return u;
    }
}
