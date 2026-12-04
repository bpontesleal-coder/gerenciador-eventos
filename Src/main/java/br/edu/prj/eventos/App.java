package br.edu.prj.eventos;

import br.edu.prj.eventos.infra.AppContext;
import br.edu.prj.eventos.infra.DadosIniciais;
import br.edu.prj.eventos.infra.Database;
import br.edu.prj.eventos.views.ContextoTela;
import br.edu.prj.eventos.views.LoginView;
import br.edu.prj.eventos.views.Mensagens;
import br.edu.prj.eventos.views.MensagensSwing;
import br.edu.prj.eventos.views.SplashScreenView;
import br.edu.prj.eventos.views.Tema;
import java.lang.reflect.InvocationTargetException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.SwingUtilities;

/** Ponto de entrada da aplicação. */
public final class App {

    public static final String NOME = "Gerenciador de Eventos";
    public static final String VERSAO = "1.0.0";

    private static final Logger LOG = Logger.getLogger(App.class.getName());

    private App() {
    }

    public static void main(String[] args) throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(Tema::aplicar);
        Mensagens mensagens = new MensagensSwing();
        SplashScreenView[] splash = new SplashScreenView[1];
        SwingUtilities.invokeAndWait(() -> {
            splash[0] = new SplashScreenView();
            splash[0].setVisible(true);
        });
        try {
            progresso(splash[0], 30, "Abrindo banco de dados...");
            AppContext app = new AppContext(Database.padrao());
            progresso(splash[0], 70, "Verificando dados iniciais...");
            new DadosIniciais(app).popularSeVazio();
            progresso(splash[0], 100, "Pronto!");
            ContextoTela ctx = contextoTela(app, mensagens);
            SwingUtilities.invokeLater(() -> {
                splash[0].dispose();
                new LoginView(ctx).setVisible(true);
            });
        } catch (RuntimeException e) {
            // o detalhe técnico vai para o log; o usuário recebe uma mensagem simples
            LOG.log(Level.SEVERE, "Falha ao iniciar o sistema", e);
            SwingUtilities.invokeLater(() -> {
                splash[0].dispose();
                mensagens.erro(null, "Não foi possível iniciar o sistema. Verifique se ele já está aberto "
                        + "e se há permissão de escrita na pasta do usuário.");
                System.exit(1);
            });
        }
    }

    /** Monta o que as telas podem usar: apenas os Controllers e as mensagens. */
    public static ContextoTela contextoTela(AppContext app, Mensagens mensagens) {
        return new ContextoTela(app.loginController, app.usuarioController, app.eventoController,
                app.midiaController, app.compartilhamentoController, app.backupController, mensagens);
    }

    private static void progresso(SplashScreenView splash, int valor, String texto) {
        SwingUtilities.invokeLater(() -> splash.progresso(valor, texto));
    }
}
