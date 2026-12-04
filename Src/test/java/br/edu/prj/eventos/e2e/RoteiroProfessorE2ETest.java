package br.edu.prj.eventos.e2e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.prj.eventos.TestSupport;
import br.edu.prj.eventos.controllers.Resposta;
import br.edu.prj.eventos.entities.Evento;
import br.edu.prj.eventos.entities.FiltroEvento;
import br.edu.prj.eventos.entities.Midia;
import br.edu.prj.eventos.entities.Usuario;
import br.edu.prj.eventos.infra.AppContext;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Teste ponta a ponta que segue o "roteiro de verificacao" do item 11.2 do enunciado,
 * passando pelas mesmas camadas usadas pelas telas (Controller -> Service -> Repository -> SQLite).
 * O teste InterfaceGraficaE2ETest faz um roteiro equivalente clicando nos componentes Swing.
 */
class RoteiroProfessorE2ETest {

    @TempDir
    Path pasta;

    private static Path copiarAmostra(Path destino, String nome) throws Exception {
        Path p = destino.resolve(nome);
        try (var in = RoteiroProfessorE2ETest.class.getResourceAsStream("/sample/" + nome)) {
            Files.write(p, in.readAllBytes());
        }
        return p;
    }

    @Test
    void roteiroCompletoDeVerificacao() throws Exception {
        // 1-2. "Instala" e executa com os dados de teste
        AppContext app = TestSupport.contextoComDados(pasta);

        // 3. Administrador consulta e gerencia usuários
        assertTrue(app.loginController.entrar("admin", "Admin@123".toCharArray()).isSucesso());
        Resposta<List<Usuario>> usuarios = app.usuarioController.listar(null, null, null);
        assertEquals(6, usuarios.getDados().size());
        Resposta<Usuario> novo = app.usuarioController.salvar(null, "Gabi Nunes", "gabi.visual",
                "Visual@123".toCharArray(), br.edu.prj.eventos.entities.Perfil.VISUALIZADOR, true);
        assertTrue(novo.isSucesso(), novo.getMensagem());
        assertFalse(app.eventoController.listarMeus(null).isSucesso(), "admin não acessa eventos");
        app.loginController.sair();

        // 4. Autor cria evento e associa imagens e vídeos
        assertTrue(app.loginController.entrar("ana.autora", "Autor@123".toCharArray()).isSucesso());
        Resposta<Evento> criado = app.eventoController.salvar(null,
                new Evento("Aniversario da Lia", LocalDate.of(2026, 12, 20), "Buffet Alegria", "10 anos"));
        assertTrue(criado.isSucesso(), criado.getMensagem());
        long eventoId = criado.getDados().getId();
        File[] arquivos = {
            copiarAmostra(pasta, "festa.png").toFile(),
            copiarAmostra(pasta, "praia.jpg").toFile(),
            copiarAmostra(pasta, "video-festa.mp4").toFile()
        };
        Resposta<List<String>> add = app.midiaController.adicionar(eventoId, arquivos);
        assertTrue(add.getDados().isEmpty(), String.valueOf(add.getDados()));
        assertEquals(3, app.midiaController.listar(eventoId, null).getDados().size());

        // 5. Compartilha com um visualizador (gabi), deixando outro (davi) sem acesso
        long gabi = novo.getDados().getId();
        long davi = TestSupport.usuario(app, "davi.visual").getId();
        assertTrue(app.compartilhamentoController.compartilhar(eventoId, gabi).isSucesso());
        assertFalse(app.compartilhamentoController.compartilhar(eventoId, gabi).isSucesso(), "duplicado");
        app.loginController.sair();

        // 6. Visualizador autorizado consulta o evento e suas mídias
        assertTrue(app.loginController.entrar("gabi.visual", "Visual@123".toCharArray()).isSucesso());
        FiltroEvento filtro = new FiltroEvento();
        filtro.setNome("aniversario");
        List<Evento> recebidos = app.eventoController.listarCompartilhadosComigo(filtro).getDados();
        assertEquals(1, recebidos.size());
        assertEquals("Ana Souza", recebidos.get(0).getAutorNome());
        assertTrue(app.eventoController.detalhar(eventoId).isSucesso());
        List<Midia> midias = app.midiaController.listar(eventoId, null).getDados();
        assertEquals(3, midias.size());
        for (Midia m : midias) {
            Resposta<Midia> aberta = app.midiaController.abrir(m.getId());
            assertTrue(aberta.isSucesso());
            assertEquals(m.getTamanho(), aberta.getDados().getConteudo().length);
        }
        assertFalse(app.eventoController.salvar(eventoId, criado.getDados()).isSucesso(), "visualizador não edita");
        app.loginController.sair();

        // 7. O outro visualizador não obtem acesso (nem chamando as funções diretamente)
        assertTrue(app.loginController.entrar("davi.visual", "Visual@123".toCharArray()).isSucesso());
        assertTrue(app.eventoController.listarCompartilhadosComigo(filtro).getDados().isEmpty());
        assertFalse(app.eventoController.detalhar(eventoId).isSucesso());
        assertFalse(app.midiaController.abrir(midias.get(0).getId()).isSucesso());
        app.loginController.sair();

        // 8. Revoga e verifica a perda do acesso
        assertTrue(app.loginController.entrar("ana.autora", "Autor@123".toCharArray()).isSucesso());
        assertTrue(app.compartilhamentoController.revogar(eventoId, gabi).isSucesso());
        app.loginController.sair();
        assertTrue(app.loginController.entrar("gabi.visual", "Visual@123".toCharArray()).isSucesso());
        assertTrue(app.eventoController.listarCompartilhadosComigo(null).getDados().isEmpty());
        assertFalse(app.eventoController.detalhar(eventoId).isSucesso());
        assertFalse(app.midiaController.abrir(midias.get(0).getId()).isSucesso());
        app.loginController.sair();

        // 9. "Fecha e reabre" a aplicação (novo contexto, mesmo arquivo) e confirma a persistencia
        for (File f : arquivos) {
            Files.delete(f.toPath()); // os originais podem sumir: o conteúdo está no banco
        }
        AppContext reaberto = TestSupport.contextoVazio(pasta);
        assertTrue(reaberto.loginController.entrar("ana.autora", "Autor@123".toCharArray()).isSucesso());
        Evento persistido = reaberto.eventoController.detalhar(eventoId).getDados();
        assertEquals("Aniversario da Lia", persistido.getNome());
        assertEquals(3, reaberto.midiaController.listar(eventoId, null).getDados().size());
        assertTrue(reaberto.compartilhamentoController.listarAutorizados(eventoId).getDados().isEmpty());
    }
}
