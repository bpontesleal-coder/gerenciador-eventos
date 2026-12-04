package br.edu.prj.eventos.ferramentas;

import br.edu.prj.eventos.App;
import br.edu.prj.eventos.entities.Evento;
import br.edu.prj.eventos.infra.AppContext;
import br.edu.prj.eventos.infra.DadosIniciais;
import br.edu.prj.eventos.infra.Database;
import br.edu.prj.eventos.views.CompartilhamentoDialog;
import br.edu.prj.eventos.views.ContextoTela;
import br.edu.prj.eventos.views.LoginView;
import br.edu.prj.eventos.views.MainView;
import br.edu.prj.eventos.views.MensagensSwing;
import br.edu.prj.eventos.views.MidiasDialog;
import br.edu.prj.eventos.views.SobreDialog;
import br.edu.prj.eventos.views.Tema;
import br.edu.prj.eventos.views.VideoDialog;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Supplier;
import javax.imageio.ImageIO;
import javax.swing.JDialog;
import javax.swing.SwingUtilities;

/**
 * Ferramenta (não é teste) que abre as telas com os dados de demonstração e salva
 * capturas em PNG para a documentação. Uso: Scripts/ferramentas.sh capturas
 */
public final class GeradorCapturas {

    /** Tempo para a janela terminar de desenhar (imagens e vídeo) antes da captura. */
    private static final long ESPERA_DESENHO_MS = 1500;

    private GeradorCapturas() {
    }

    public static void main(String[] args) throws Exception {
        Path saida = Path.of(args.length > 0 ? args[0] : "Docs/imagens");
        Files.createDirectories(saida);
        Path pasta = Files.createTempDirectory("capturas");
        AppContext app = new AppContext(new Database(pasta.resolve("demo.db").toString()));
        new DadosIniciais(app).popularSeVazio();
        SwingUtilities.invokeAndWait(Tema::aplicar);
        ContextoTela ctx = App.contextoTela(app, new MensagensSwing());

        LoginView login = criar(() -> new LoginView(ctx));
        capturar(login, saida.resolve("01-login.png"));

        MainView admin = entrar(ctx, login, "admin", "Admin@123");
        capturar(admin, saida.resolve("02-administrador-usuarios.png"));
        fechar(admin, ctx);

        MainView autor = entrar(ctx, login, "ana.autora", "Autor@123");
        capturar(autor, saida.resolve("03-autor-meus-eventos.png"));
        Evento formatura = ctx.eventos().listarMeus(null).getDados().stream()
                .filter(e -> e.getNome().startsWith("Formatura")).findFirst().orElseThrow();
        capturarDialogo(() -> new MidiasDialog(autor, ctx, formatura), saida.resolve("04-autor-midias.png"));
        capturarDialogo(() -> new CompartilhamentoDialog(autor, ctx, formatura),
                saida.resolve("05-autor-compartilhamento.png"));
        Path video = pasta.resolve("video-festa.mp4");
        try (InputStream in = GeradorCapturas.class.getResourceAsStream("/sample/video-festa.mp4")) {
            Files.write(video, in.readAllBytes());
        }
        capturarDialogo(() -> new VideoDialog(autor, "video-festa.mp4", video), saida.resolve("08-player-video.png"));
        fechar(autor, ctx);

        MainView visualizador = entrar(ctx, login, "bia.visual", "Visual@123");
        capturar(visualizador, saida.resolve("06-visualizador-compartilhados.png"));
        capturarDialogo(() -> new SobreDialog(visualizador), saida.resolve("07-sobre.png"));
        fechar(visualizador, ctx);
        System.exit(0);
    }

    private static <T extends Window> T criar(Supplier<T> fabrica) throws Exception {
        Object[] janela = new Object[1];
        SwingUtilities.invokeAndWait(() -> {
            janela[0] = fabrica.get();
            ((Window) janela[0]).setVisible(true);
        });
        @SuppressWarnings("unchecked")
        T resultado = (T) janela[0];
        return resultado;
    }

    private static MainView entrar(ContextoTela ctx, LoginView login, String usuario, String senha) throws Exception {
        ctx.login().entrar(usuario, senha.toCharArray());
        return criar(() -> new MainView(ctx, login));
    }

    private static void fechar(MainView janela, ContextoTela ctx) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            janela.dispose();
            ctx.login().sair();
        });
    }

    /** Abre o diálogo sem bloquear (não modal), captura e fecha. */
    private static void capturarDialogo(Supplier<JDialog> fabrica, Path arquivo) throws Exception {
        JDialog dialogo = criar(() -> {
            JDialog d = fabrica.get();
            d.setModal(false);
            return d;
        });
        capturar(dialogo, arquivo);
        SwingUtilities.invokeAndWait(dialogo::dispose);
    }

    private static void capturar(Window janela, Path arquivo) throws Exception {
        Thread.sleep(ESPERA_DESENHO_MS);
        BufferedImage img = new BufferedImage(janela.getWidth(), janela.getHeight(), BufferedImage.TYPE_INT_RGB);
        SwingUtilities.invokeAndWait(() -> janela.paint(img.getGraphics()));
        ImageIO.write(img, "png", arquivo.toFile());
        System.out.println("Captura: " + arquivo);
    }
}
