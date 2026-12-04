package br.edu.prj.eventos.e2e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.prj.eventos.App;
import br.edu.prj.eventos.TestSupport;
import br.edu.prj.eventos.entities.Evento;
import br.edu.prj.eventos.entities.Perfil;
import br.edu.prj.eventos.views.CompartilhamentoDialog;
import br.edu.prj.eventos.views.ContextoTela;
import br.edu.prj.eventos.views.EventoFormDialog;
import br.edu.prj.eventos.views.EventosCompartilhadosPanel;
import br.edu.prj.eventos.views.LoginView;
import br.edu.prj.eventos.views.MainView;
import br.edu.prj.eventos.views.Mensagens;
import br.edu.prj.eventos.views.MeusEventosPanel;
import br.edu.prj.eventos.views.MidiasDialog;
import br.edu.prj.eventos.views.MinhaContaDialog;
import br.edu.prj.eventos.views.UsuarioFormDialog;
import br.edu.prj.eventos.views.UsuariosPanel;
import br.edu.prj.eventos.views.VideoDialog;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javax.swing.AbstractButton;
import javax.swing.JComboBox;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.text.JTextComponent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Testes E2E pela INTERFACE GRÁFICA: preenchem campos e clicam nos botões reais das telas,
 * localizando os componentes pelo nome (setName). As janelas modais não são exibidas
 * (os diálogos são criados e acionados diretamente) e as mensagens são capturadas.
 *
 * Precisa de uma tela: roda normalmente no Windows/Mac; no Linux sem monitor use
 * "xvfb-run mvn verify" (ver Scripts/testes.sh). Em ambiente headless o teste é ignorado.
 */
class InterfaceGraficaE2ETest {

    @TempDir
    Path pasta;
    private ContextoTela ctx;
    private LoginView login;
    private final List<String> mensagens = new ArrayList<>();
    private final List<String> erros = new ArrayList<>();

    @BeforeEach
    void preparar() throws Exception {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless(), "Sem tela disponível (use xvfb-run)");
        ctx = App.contextoTela(TestSupport.contextoComDados(pasta), new MensagensCapturadas());
        SwingUtilities.invokeAndWait(() -> {
            login = new LoginView(ctx);
            login.setVisible(true);
        });
    }

    @AfterEach
    void finalizar() throws Exception {
        if (login != null) {
            SwingUtilities.invokeAndWait(() -> {
                if (login.getJanelaPrincipal() != null) {
                    login.getJanelaPrincipal().dispose();
                }
                login.dispose();
            });
        }
    }

    /** Em vez de abrir caixas de diálogo, guarda as mensagens para o teste conferir. */
    private class MensagensCapturadas implements Mensagens {
        @Override
        public void info(Component pai, String mensagem) {
            mensagens.add(mensagem);
        }

        @Override
        public void erro(Component pai, String mensagem) {
            erros.add(mensagem);
        }

        @Override
        public boolean confirmar(Component pai, String mensagem) {
            mensagens.add("CONFIRMAR: " + mensagem);
            return true;
        }

        @Override
        public char[] pedirSenha(Component pai, String mensagem) {
            return "Nova1234".toCharArray();
        }
    }

    // ---------- utilitários para achar e acionar componentes ----------

    @SuppressWarnings("unchecked")
    private static <T extends Component> T achar(Container raiz, String nome) {
        for (Component c : raiz.getComponents()) {
            if (nome.equals(c.getName())) {
                return (T) c;
            }
            if (c instanceof Container sub) {
                T achado = achar(sub, nome);
                if (achado != null) {
                    return achado;
                }
            }
        }
        return null;
    }

    private static <T extends Component> T exigir(Container raiz, String nome) {
        T c = achar(raiz, nome);
        assertNotNull(c, "Componente não encontrado: " + nome);
        return c;
    }

    private static void ui(Runnable r) throws Exception {
        SwingUtilities.invokeAndWait(r);
    }

    private void digitar(Container raiz, String nome, String texto) throws Exception {
        ui(() -> ((JTextComponent) exigir(raiz, nome)).setText(texto));
    }

    private void clicar(Container raiz, String nome) throws Exception {
        ui(() -> ((AbstractButton) exigir(raiz, nome)).doClick());
    }

    private MainView entrar(String usuario, String senha) throws Exception {
        digitar(login, "campoLogin", usuario);
        digitar(login, "campoSenha", senha);
        clicar(login, "botaoEntrar");
        MainView main = login.getJanelaPrincipal();
        assertNotNull(main, "login falhou: " + erros);
        return main;
    }

    private void sair(MainView main) throws Exception {
        clicar(main, "botaoSair");
        assertNull(login.getJanelaPrincipal());
    }

    private static int linhaDoEvento(JTable tabela, String nome) {
        for (int i = 0; i < tabela.getRowCount(); i++) {
            if (nome.equals(tabela.getValueAt(i, 1))) {
                return i;
            }
        }
        return -1;
    }

    // ---------- cenarios ----------

    @Test
    void loginInvalidoMostraMensagemEContinuaNaTelaDeLogin() throws Exception {
        digitar(login, "campoLogin", "admin");
        digitar(login, "campoSenha", "senhaErrada1");
        clicar(login, "botaoEntrar");
        assertNull(login.getJanelaPrincipal());
        assertEquals(List.of("Login ou senha inválidos."), erros);
    }

    @Test
    void cadaPerfilVeSomenteSuasTelas() throws Exception {
        MainView admin = entrar("admin", "Admin@123");
        assertEquals(1, admin.getAbas().getTabCount());
        assertTrue(admin.getAbas().getComponentAt(0) instanceof UsuariosPanel);
        JTable usuarios = exigir(admin, "tabelaUsuarios");
        assertEquals(6, usuarios.getRowCount());
        digitar(admin, "filtroLogin", "visual");
        clicar(admin, "botaoBuscar");
        assertEquals(2, usuarios.getRowCount()); // bia.visual e davi.visual
        sair(admin);

        MainView autor = entrar("ana.autora", "Autor@123");
        assertTrue(autor.getAbas().getComponentAt(0) instanceof MeusEventosPanel);
        assertEquals(3, ((JTable) exigir(autor, "tabelaMeusEventos")).getRowCount());
        sair(autor);

        MainView vis = entrar("bia.visual", "Visual@123");
        assertTrue(vis.getAbas().getComponentAt(0) instanceof EventosCompartilhadosPanel);
        assertEquals(2, ((JTable) exigir(vis, "tabelaCompartilhados")).getRowCount());
        sair(vis);
    }

    @Test
    void autorCriaEventoComMidiasCompartilhaEVisualizadorConsultaAteRevogar() throws Exception {
        // Autor cria o evento pela tela de cadastro
        MainView autor = entrar("carlos.autor", "Autor@123");
        EventoFormDialog[] form = new EventoFormDialog[1];
        ui(() -> form[0] = new EventoFormDialog(autor, ctx, null));
        digitar(form[0], "campoNomeEvento", "Campeonato de Xadrez");
        digitar(form[0], "campoDataEvento", "05/12/2026");
        digitar(form[0], "campoLocalEvento", "Biblioteca Central");
        digitar(form[0], "campoDescricaoEvento", "Torneio interno");
        clicar(form[0], "botaoSalvarEvento");
        Evento criado = form[0].getSalvo();
        assertNotNull(criado, "erros: " + erros);

        MeusEventosPanel painel = (MeusEventosPanel) autor.getAbas().getComponentAt(0);
        ui(painel::carregar);
        assertTrue(linhaDoEvento(painel.getTabela(), "Campeonato de Xadrez") >= 0);

        // Associa imagens e vídeo pela tela de mídias
        Path img = pasta.resolve("trilha.jpg");
        Path vid = pasta.resolve("video-praia.mp4");
        Files.write(img, getClass().getResourceAsStream("/sample/trilha.jpg").readAllBytes());
        Files.write(vid, getClass().getResourceAsStream("/sample/video-praia.mp4").readAllBytes());
        MidiasDialog[] midias = new MidiasDialog[1];
        ui(() -> midias[0] = new MidiasDialog(autor, ctx, criado));
        ui(() -> midias[0].getGaleria().adicionarArquivos(new File[]{img.toFile(), vid.toFile()}));
        assertEquals(1, midias[0].getGaleria().getQuantidadeImagens());
        assertEquals(1, midias[0].getGaleria().getQuantidadeVideos());
        ui(midias[0]::dispose);

        // Compartilha com a Bia pela tela de compartilhamento
        CompartilhamentoDialog[] comp = new CompartilhamentoDialog[1];
        ui(() -> comp[0] = new CompartilhamentoDialog(autor, ctx, criado));
        JComboBox<?> combo = exigir(comp[0], "comboVisualizadores");
        ui(() -> {
            for (int i = 0; i < combo.getItemCount(); i++) {
                if (combo.getItemAt(i).toString().contains("bia.visual")) {
                    combo.setSelectedIndex(i);
                }
            }
        });
        clicar(comp[0], "botaoConcederAcesso");
        JTable autorizados = exigir(comp[0], "tabelaAutorizados");
        assertEquals(1, autorizados.getRowCount());
        sair(autor);

        // Visualizadora autorizada ve o evento; Davi não ve
        MainView bia = entrar("bia.visual", "Visual@123");
        assertTrue(linhaDoEvento(exigir(bia, "tabelaCompartilhados"), "Campeonato de Xadrez") >= 0);
        sair(bia);
        MainView davi = entrar("davi.visual", "Visual@123");
        assertEquals(-1, linhaDoEvento(exigir(davi, "tabelaCompartilhados"), "Campeonato de Xadrez"));
        sair(davi);

        // Autor revoga (com confirmação) e a Bia perde o acesso
        MainView autor2 = entrar("carlos.autor", "Autor@123");
        ui(() -> comp[0] = new CompartilhamentoDialog(autor2, ctx, criado));
        JTable aut2 = exigir(comp[0], "tabelaAutorizados");
        ui(() -> aut2.setRowSelectionInterval(0, 0));
        clicar(comp[0], "botaoRevogar");
        assertEquals(0, aut2.getRowCount());
        assertTrue(mensagens.stream().anyMatch(m -> m.startsWith("CONFIRMAR: Revogar")));
        sair(autor2);
        MainView bia2 = entrar("bia.visual", "Visual@123");
        assertEquals(-1, linhaDoEvento(exigir(bia2, "tabelaCompartilhados"), "Campeonato de Xadrez"));
        sair(bia2);
    }

    @Test
    void validacaoNaTelaDeCadastroDeEvento() throws Exception {
        MainView autor = entrar("ana.autora", "Autor@123");
        EventoFormDialog[] form = new EventoFormDialog[1];
        ui(() -> form[0] = new EventoFormDialog(autor, ctx, null));
        digitar(form[0], "campoNomeEvento", "Sem data");
        digitar(form[0], "campoLocalEvento", "Lugar");
        clicar(form[0], "botaoSalvarEvento");
        assertNull(form[0].getSalvo());
        assertTrue(erros.get(erros.size() - 1).contains("data válida"));
        sair(autor);
    }

    @Test
    void playerDeVideoAbreEApagaOTemporarioAoFechar() throws Exception {
        Path pastaVideo = Files.createDirectory(pasta.resolve("video"));
        Path video = pastaVideo.resolve("video-festa.mp4");
        Files.write(video, getClass().getResourceAsStream("/sample/video-festa.mp4").readAllBytes());
        VideoDialog[] player = new VideoDialog[1];
        ui(() -> {
            player[0] = new VideoDialog(login, "video-festa.mp4", video);
            player[0].setModal(false);
            player[0].setVisible(true);
        });
        exigir(player[0], "botaoPlay");
        exigir(player[0], "botaoPausa");
        exigir(player[0], "botaoParar");
        ui(player[0]::dispose);
        ui(() -> { }); // processa o evento "janela fechada", que agenda a limpeza
        // a limpeza roda na thread do JavaFX; esta tarefa entra na fila depois dela
        CountDownLatch fila = new CountDownLatch(1);
        Platform.runLater(fila::countDown);
        assertTrue(fila.await(10, TimeUnit.SECONDS));
        assertFalse(Files.exists(video), "o arquivo temporário do vídeo deve ser apagado");
    }

    @Test
    void administradorCadastraUsuarioQueTrocaAPropriaSenha() throws Exception {
        MainView admin = entrar("admin", "Admin@123");
        UsuarioFormDialog[] form = new UsuarioFormDialog[1];
        ui(() -> form[0] = new UsuarioFormDialog(admin, ctx, null));
        digitar(form[0], "campoNomeUsuario", "Fernanda Dias");
        digitar(form[0], "campoLoginUsuario", "fernanda.autora");
        digitar(form[0], "campoSenhaUsuario", "Inicial1");
        JComboBox<?> perfil = exigir(form[0], "campoPerfil");
        ui(() -> perfil.setSelectedItem(Perfil.AUTOR));
        clicar(form[0], "botaoSalvarUsuario");
        assertTrue(form[0].isSalvo(), "erros: " + erros);
        sair(admin);

        MainView fernanda = entrar("fernanda.autora", "Inicial1");
        assertTrue(fernanda.getAbas().getComponentAt(0) instanceof MeusEventosPanel);
        MinhaContaDialog[] conta = new MinhaContaDialog[1];
        ui(() -> conta[0] = new MinhaContaDialog(fernanda, ctx));
        digitar(conta[0], "campoSenhaAtual", "Inicial1");
        digitar(conta[0], "campoNovaSenha", "Trocada2");
        digitar(conta[0], "campoConfirmaSenha", "Trocada2");
        clicar(conta[0], "botaoAlterarSenha");
        assertTrue(erros.isEmpty(), "erros: " + erros);
        sair(fernanda);

        digitar(login, "campoLogin", "fernanda.autora");
        digitar(login, "campoSenha", "Inicial1");
        clicar(login, "botaoEntrar");
        assertNull(login.getJanelaPrincipal(), "a senha antiga não pode mais entrar");
        sair(entrar("fernanda.autora", "Trocada2"));
    }
}
