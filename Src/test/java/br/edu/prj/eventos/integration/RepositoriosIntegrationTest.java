package br.edu.prj.eventos.integration;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.prj.eventos.TestSupport;
import br.edu.prj.eventos.entities.Compartilhamento;
import br.edu.prj.eventos.entities.Evento;
import br.edu.prj.eventos.entities.FiltroEvento;
import br.edu.prj.eventos.entities.Midia;
import br.edu.prj.eventos.entities.Perfil;
import br.edu.prj.eventos.entities.TipoMidia;
import br.edu.prj.eventos.entities.Usuario;
import br.edu.prj.eventos.infra.AppContext;
import br.edu.prj.eventos.infra.DataAccessException;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Repositories + SQLite real (arquivo temporário, isolado do banco de producao). */
class RepositoriosIntegrationTest {

    @TempDir
    Path pasta;
    private AppContext ctx;
    private Usuario autor;
    private Usuario vis;

    @BeforeEach
    void preparar() {
        ctx = TestSupport.contextoVazio(pasta);
        autor = ctx.usuarioRepository.inserir(novo("Ana", "ana", Perfil.AUTOR));
        vis = ctx.usuarioRepository.inserir(novo("Bia", "bia", Perfil.VISUALIZADOR));
    }

    private static Usuario novo(String nome, String login, Perfil p) {
        Usuario u = new Usuario(null, nome, login, p, true);
        u.setSenhaHash("h");
        u.setSalt("s");
        return u;
    }

    @Test
    void loginUnicoGarantidoTambemPeloBanco() {
        assertTrue(ctx.usuarioRepository.existeLogin("ANA", null)); // COLLATE NOCASE
        assertFalse(ctx.usuarioRepository.existeLogin("ana", autor.getId()));
        assertThrows(DataAccessException.class, () -> ctx.usuarioRepository.inserir(novo("Outra", "ana", Perfil.AUTOR)));
    }

    @Test
    void filtrosDeUsuarios() {
        assertEquals(1, ctx.usuarioRepository.listar("an", null, null).size());
        assertEquals(1, ctx.usuarioRepository.listar(null, null, Perfil.VISUALIZADOR).size());
        assertEquals(0, ctx.usuarioRepository.listar(null, "zzz", null).size());
    }

    @Test
    void crudDeEventoEFiltros() {
        Evento e = new Evento("Formatura", LocalDate.of(2026, 12, 18), "Teatro", "desc");
        e.setAutorId(autor.getId());
        ctx.eventoRepository.inserir(e);
        Evento e2 = new Evento("Churrasco", LocalDate.of(2026, 3, 1), "Clube", null);
        e2.setAutorId(autor.getId());
        ctx.eventoRepository.inserir(e2);

        FiltroEvento f = new FiltroEvento();
        f.setNome("form");
        assertEquals(1, ctx.eventoRepository.listarPorAutor(autor.getId(), f).size());
        f = new FiltroEvento();
        f.setDataInicio(LocalDate.of(2026, 6, 1));
        assertEquals("Formatura", ctx.eventoRepository.listarPorAutor(autor.getId(), f).get(0).getNome());
        f = new FiltroEvento();
        f.setOrdenacao(FiltroEvento.Ordenacao.NOME);
        assertEquals("Churrasco", ctx.eventoRepository.listarPorAutor(autor.getId(), f).get(0).getNome());

        e.setNome("Formatura 2026");
        ctx.eventoRepository.atualizar(e);
        assertEquals("Formatura 2026", ctx.eventoRepository.buscarPorId(e.getId()).orElseThrow().getNome());
        assertEquals("Ana", ctx.eventoRepository.buscarPorId(e.getId()).orElseThrow().getAutorNome());
    }

    @Test
    void conteudoDaMidiaFicaGravadoComoBlobNoSqlite() throws Exception {
        Evento e = new Evento("Festa", LocalDate.of(2026, 1, 1), "Casa", null);
        e.setAutorId(autor.getId());
        ctx.eventoRepository.inserir(e);
        byte[] bytes = {1, 2, 3, 4, 5};
        Midia m = new Midia();
        m.setEventoId(e.getId());
        m.setTipo(TipoMidia.IMAGEM);
        m.setNomeArquivo("x.png");
        m.setMimeType("image/png");
        m.setTamanho(5);
        m.setDataInclusao(LocalDateTime.now().withNano(0));
        m.setConteudo(bytes);
        ctx.midiaRepository.inserir(m);

        // a listagem não carrega os bytes; a busca completa sim
        assertNull(ctx.midiaRepository.listarPorEvento(e.getId(), null).get(0).getConteudo());
        assertArrayEquals(bytes, ctx.midiaRepository.buscarComConteudo(m.getId()).orElseThrow().getConteudo());

        try (Connection c = ctx.database.getConnection(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT typeof(conteudo), length(conteudo) FROM midias")) {
            assertTrue(rs.next());
            assertEquals("blob", rs.getString(1));
            assertEquals(5, rs.getInt(2));
        }
    }

    @Test
    void compartilhamentoUnicoECascataAoExcluirEvento() {
        Evento e = new Evento("Festa", LocalDate.of(2026, 1, 1), "Casa", null);
        e.setAutorId(autor.getId());
        ctx.eventoRepository.inserir(e);
        Compartilhamento c = new Compartilhamento();
        c.setEventoId(e.getId());
        c.setVisualizadorId(vis.getId());
        c.setDataCompartilhamento(LocalDateTime.now());
        ctx.compartilhamentoRepository.inserir(c);
        assertTrue(ctx.compartilhamentoRepository.existe(e.getId(), vis.getId()));
        assertThrows(DataAccessException.class, () -> ctx.compartilhamentoRepository.inserir(c)); // UNIQUE
        List<Evento> recebidos = ctx.eventoRepository.listarCompartilhadosCom(vis.getId(), null);
        assertEquals(1, recebidos.size());

        ctx.eventoRepository.excluir(e.getId());
        assertFalse(ctx.compartilhamentoRepository.existe(e.getId(), vis.getId()));
    }

    @Test
    void textoComAspasNaoQuebraConsultas() {
        // entrada maliciosa tratada como texto comum (consultas parametrizadas)
        assertEquals(0, ctx.usuarioRepository.listar("' OR '1'='1", null, null).size());
        Evento e = new Evento("O'Brien \"; DROP TABLE eventos; --", LocalDate.of(2026, 1, 1), "Casa", null);
        e.setAutorId(autor.getId());
        ctx.eventoRepository.inserir(e);
        assertEquals(e.getNome(), ctx.eventoRepository.buscarPorId(e.getId()).orElseThrow().getNome());
    }
}
