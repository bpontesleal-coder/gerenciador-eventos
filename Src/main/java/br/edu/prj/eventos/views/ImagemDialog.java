package br.edu.prj.eventos.views;

import java.awt.Dimension;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.image.BufferedImage;
import javax.swing.ImageIcon;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JScrollPane;

/** Exibe a imagem ampliada (reduzida apenas se for maior que a tela). */
public class ImagemDialog extends JDialog {

    public ImagemDialog(Window pai, String titulo, BufferedImage img) {
        super(pai, titulo, ModalityType.APPLICATION_MODAL);
        Dimension tela = Toolkit.getDefaultToolkit().getScreenSize();
        double escala = Math.min(1.0, Math.min((tela.width * 0.85) / img.getWidth(), (tela.height * 0.8) / img.getHeight()));
        Image mostrada = escala < 1.0
                ? img.getScaledInstance((int) (img.getWidth() * escala), (int) (img.getHeight() * escala), Image.SCALE_SMOOTH)
                : img;
        add(new JScrollPane(new JLabel(new ImageIcon(mostrada))));
        pack();
        setLocationRelativeTo(pai);
    }
}
