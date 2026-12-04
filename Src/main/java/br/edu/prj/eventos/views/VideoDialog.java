package br.edu.prj.eventos.views;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javafx.application.Platform;
import javafx.embed.swing.JFXPanel;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.util.Duration;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingUtilities;

/**
 * Player de vídeo embutido na aplicação, feito com JavaFX Media dentro de um JFXPanel.
 * Toda chamada ao player acontece na thread do JavaFX (Platform.runLater) e toda
 * atualização de tela Swing acontece na thread do Swing (SwingUtilities.invokeLater).
 * Ao fechar a janela o player é liberado e o arquivo temporário é apagado.
 */
public class VideoDialog extends JDialog {

    private static final int LARGURA = 800;
    private static final int ALTURA = 450;

    private final Path arquivo;
    private final JFXPanel tela = new JFXPanel();
    private final JSlider progresso = Tema.comNome(new JSlider(0, 1000, 0), "progressoVideo");
    private final JLabel tempo = new JLabel("00:00 / 00:00");
    private final JLabel status = Tema.comNome(new JLabel("Carregando..."), "statusVideo");
    private MediaPlayer player;
    private boolean arrastando;

    public VideoDialog(Window pai, String titulo, Path arquivo) {
        super(pai, "Vídeo: " + titulo, ModalityType.APPLICATION_MODAL);
        this.arquivo = arquivo;
        setIconImages(Tema.iconesJanela());
        Platform.setImplicitExit(false);

        tela.setPreferredSize(new Dimension(LARGURA, ALTURA));
        tela.setBackground(Color.BLACK);

        JButton play = Tema.comNome(Tema.botaoPrimario("Reproduzir", Icones.PLAY), "botaoPlay");
        JButton pausa = Tema.comNome(Tema.botao("Pausar", Icones.PAUSA), "botaoPausa");
        JButton parar = Tema.comNome(Tema.botao("Parar", Icones.PARAR), "botaoParar");
        play.addActionListener(e -> noPlayer(MediaPlayer::play));
        pausa.addActionListener(e -> noPlayer(MediaPlayer::pause));
        parar.addActionListener(e -> noPlayer(MediaPlayer::stop));

        progresso.addChangeListener(e -> {
            arrastando = progresso.getValueIsAdjusting();
            if (arrastando) {
                double fracao = progresso.getValue() / 1000.0;
                noPlayer(p -> p.seek(p.getTotalDuration().multiply(fracao)));
            }
        });

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botoes.add(play);
        botoes.add(pausa);
        botoes.add(parar);
        botoes.add(tempo);
        JPanel controles = new JPanel(new BorderLayout(0, 6));
        controles.setBorder(BorderFactory.createEmptyBorder(8, 10, 10, 10));
        controles.add(progresso, BorderLayout.NORTH);
        controles.add(botoes, BorderLayout.CENTER);
        controles.add(status, BorderLayout.SOUTH);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(tela, BorderLayout.CENTER);
        raiz.add(controles, BorderLayout.SOUTH);
        setContentPane(raiz);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                liberar();
            }
        });
        Platform.runLater(this::criarPlayer);
        pack();
        setLocationRelativeTo(pai);
    }

    /** Executado na thread do JavaFX. */
    private void criarPlayer() {
        Media media = new Media(arquivo.toUri().toString());
        player = new MediaPlayer(media);
        MediaView view = new MediaView(player);
        view.setFitWidth(LARGURA);
        view.setFitHeight(ALTURA);
        view.setPreserveRatio(true);
        StackPane centro = new StackPane(view);
        centro.setStyle("-fx-background-color: black;");
        tela.setScene(new Scene(centro, LARGURA, ALTURA));

        player.setOnReady(() -> {
            atualizarStatus("Pronto para reproduzir.");
            atualizarTempo(Duration.ZERO, media.getDuration());
        });
        player.setOnPlaying(() -> atualizarStatus("Reproduzindo."));
        player.setOnPaused(() -> atualizarStatus("Pausado."));
        player.setOnStopped(() -> atualizarStatus("Parado."));
        player.setOnEndOfMedia(() -> {
            player.stop();
            atualizarStatus("Fim do vídeo.");
        });
        player.setOnError(() -> atualizarStatus("Não foi possível reproduzir este vídeo (codificação não suportada)."));
        player.currentTimeProperty().addListener((obs, antes, agora) -> atualizarTempo(agora, player.getTotalDuration()));
    }

    private void noPlayer(java.util.function.Consumer<MediaPlayer> acao) {
        Platform.runLater(() -> {
            if (player != null) {
                acao.accept(player);
            }
        });
    }

    private void atualizarStatus(String texto) {
        SwingUtilities.invokeLater(() -> status.setText(texto));
    }

    private void atualizarTempo(Duration atual, Duration total) {
        SwingUtilities.invokeLater(() -> {
            tempo.setText(Formatos.duracao(atual.toSeconds()) + " / " + Formatos.duracao(total.toSeconds()));
            if (!arrastando && total.toMillis() > 0) {
                progresso.setValue((int) (1000 * atual.toMillis() / total.toMillis()));
            }
        });
    }

    /** Libera o player e apaga o arquivo temporário (e a pasta exclusiva dele). */
    private void liberar() {
        Platform.runLater(() -> {
            if (player != null) {
                player.dispose();
                player = null;
            }
            try {
                Files.deleteIfExists(arquivo);
                Files.deleteIfExists(arquivo.getParent());
            } catch (IOException e) {
                // se o sistema ainda estiver usando o arquivo, ele é apagado ao fechar a aplicação
            }
        });
    }

    public String getStatus() {
        return status.getText();
    }
}
