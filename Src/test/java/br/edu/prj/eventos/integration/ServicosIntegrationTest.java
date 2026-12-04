package br.edu.prj.eventos.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.prj.eventos.TestSupport;
import br.edu.prj.eventos.entities.Evento;
import br.edu.prj.eventos.entities.Midia;
import br.edu.prj.eventos.entities.Perfil;
import br.edu.prj.eventos.entities.TipoMidia;
import br.edu.prj.eventos.entities.Usuario;
import br.edu.prj.eventos.infra.AppContext;
import br.edu.prj.eventos.services.AcessoNegadoException;
import br.edu.prj.eventos.services.NegocioException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Services + Repositories + SQLite reais, usando os dados de demonstracao. */
class ServicosIntegrationTest {

    @TempDir
    Path pasta;
    private AppContext ctx;
    private Usuario admin;
    private Usuario ana;
    private Usuario carlos;
    private Usuario bia;
    private Usuario davi;

    @BeforeEach
    void preparar() {
        ctx = TestSupport.contextoComDados(pasta);
        admin = TestSupport.usuario(ctx, "admin");
        ana = TestSupport.usuario(ctx, "ana.autora");
        carlos = TestSupport.usuario(ctx, "carlos.autor");
        bia = TestSupport.usuario(ctx, "bia.visual");
        davi = TestSupport.usuario(ctx, "davi.visual");
    }

    @Test
    void dadosDeDemonstracaoCriados() {
        assertEquals(6, ctx.usuarioService.listar(admin, null, null, null).size());
        assertEquals(3, ctx.eventoService.listarMeus(ana, null).size());
        assertEquals(2, ctx.eventoService.listarCompartilhadosComigo(bia, null).size());
        assertEquals(2, ctx.eventoService.listarCompartilhadosComigo(davi, null).size());
    }

    @Test
    void autenticacaoComSenhasComHash() {
        assertEquals("ana.autora", ctx.authService.autenticar("ana.autora", "Autor@123".toCharArray()).getLogin());
        assertThrows(AcessoNegadoException.class, () -> ctx.authService.autenticar("ana.autora", "errada1".toCharArray()));
        assertThrows(AcessoNegadoException.class, () -> ctx.authService.autenticar("naoexiste", "Autor@123".toCharArray()));
        assertThrows(AcessoNegadoException.class, () -> ctx.authService.autenticar("eva.inativa", "Visual@123".toCharArray()));
    }

    @Test
    void compartilharRevogarEImpedirDuplicidade() {
        Evento reuniao = ctx.eventoService.listarMeus(ana, null).stream()
                .filter(e -> e.getNome().startsWith("Reunião")).findFirst().orElseThrow();
        assertThrows(AcessoNegadoException.class, () -> ctx.eventoService.buscarParaLeitura(davi, reuniao.getId()));

        ctx.compartilhamentoService.compartilhar(ana, reuniao.getId(), davi.getId());
        assertThrows(NegocioException.class,
                () -> ctx.compartilhamentoService.compartilhar(ana, reuniao.getId(), davi.getId()));
        assertEquals(reuniao.getNome(), ctx.eventoService.buscarParaLeitura(davi, reuniao.getId()).getNome());
        assertFalse(ctx.midiaService.listar(davi, reuniao.getId(), TipoMidia.IMAGEM).isEmpty());

        ctx.compartilhamentoService.revogar(ana, reuniao.getId(), davi.getId());
        assertThrows(AcessoNegadoException.class, () -> ctx.eventoService.buscarParaLeitura(davi, reuniao.getId()));
        assertThrows(AcessoNegadoException.class, () -> ctx.midiaService.listar(davi, reuniao.getId(), null));
    }

    @Test
    void naoCompartilhaComAutorNemComContaDesativada() {
        Evento ev = ctx.eventoService.listarMeus(ana, null).get(0);
        assertThrows(NegocioException.class, () -> ctx.compartilhamentoService.compartilhar(ana, ev.getId(), carlos.getId()));
        Usuario eva = TestSupport.usuario(ctx, "eva.inativa");
        assertThrows(NegocioException.class, () -> ctx.compartilhamentoService.compartilhar(ana, ev.getId(), eva.getId()));
        assertThrows(AcessoNegadoException.class, () -> ctx.compartilhamentoService.compartilhar(carlos, ev.getId(), bia.getId()));
    }

    @Test
    void midiaContinuaDisponivelAposApagarOriginalEReabrirOBanco() throws Exception {
        Evento ev = ctx.eventoService.criar(ana, new Evento("Teste", LocalDate.of(2026, 2, 2), "Lab", null));
        Path original = pasta.resolve("foto.jpg");
        try (var in = getClass().getResourceAsStream("/sample/praia.jpg")) {
            Files.write(original, in.readAllBytes());
        }
        Midia m = ctx.midiaService.adicionarArquivo(ana, ev.getId(), original);
        Files.delete(original);

        AppContext reaberto = TestSupport.contextoVazio(pasta); // mesmo arquivo de banco
        Midia lida = reaberto.midiaService.obterConteudo(ana, m.getId());
        assertEquals(m.getTamanho(), lida.getConteudo().length);
        assertTrue(lida.getConteudo().length > 1000);
    }

    @Test
    void usuarioTrocaAPropriaSenha() {
        ctx.authService.alterarPropriaSenha(bia, "Visual@123".toCharArray(), "Nova1234".toCharArray(),
                "Nova1234".toCharArray());
        assertEquals(bia.getId(), ctx.authService.autenticar("bia.visual", "Nova1234".toCharArray()).getId());
        assertThrows(br.edu.prj.eventos.services.ValidacaoException.class,
                () -> ctx.authService.alterarPropriaSenha(bia, "errada".toCharArray(), "Outra123".toCharArray(),
                        "Outra123".toCharArray()));
    }

    @Test
    void crudCompletoDeUsuarioPeloAdministrador() {
        Usuario novo = ctx.usuarioService.criar(admin, "Fulano", "fulano", "Senha123".toCharArray(), Perfil.VISUALIZADOR);
        ctx.usuarioService.atualizar(admin, novo.getId(), "Fulano de Tal", "fulano.tal", Perfil.AUTOR, true);
        assertEquals("fulano.tal", ctx.usuarioService.buscar(admin, novo.getId()).getLogin());
        ctx.usuarioService.excluir(admin, novo.getId());
        assertThrows(NegocioException.class, () -> ctx.usuarioService.buscar(admin, novo.getId()));
    }
}
