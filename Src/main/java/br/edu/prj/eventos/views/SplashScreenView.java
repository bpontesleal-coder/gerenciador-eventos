package br.edu.prj.eventos.views;

import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JWindow;

/** Tela de abertura exibida enquanto o banco de dados é preparado. */
public class SplashScreenView extends JWindow {

    private final JProgressBar barra = new JProgressBar(0, 100);
    private final JLabel status = new JLabel("Iniciando...");

    public SplashScreenView() {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBorder(BorderFactory.createLineBorder(Tema.ROXO_ESCURO, 1));
        raiz.add(new JLabel(new ImageIcon(SplashScreenView.class.getResource("/splash.png"))), BorderLayout.CENTER);

        JPanel rodape = new JPanel(new BorderLayout(0, 6));
        rodape.setBackground(Tema.ROXO_ESCURO);
        rodape.setBorder(BorderFactory.createEmptyBorder(8, 14, 12, 14));
        status.setForeground(Color.WHITE);
        barra.setForeground(Tema.LARANJA);
        rodape.add(status, BorderLayout.NORTH);
        rodape.add(barra, BorderLayout.SOUTH);
        raiz.add(rodape, BorderLayout.SOUTH);

        setContentPane(raiz);
        setIconImages(Tema.iconesJanela());
        pack();
        setLocationRelativeTo(null);
    }

    public void progresso(int valor, String texto) {
        barra.setValue(valor);
        status.setText(texto);
    }
}
