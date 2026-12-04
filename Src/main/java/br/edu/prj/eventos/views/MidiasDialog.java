package br.edu.prj.eventos.views;

import br.edu.prj.eventos.entities.Evento;
import java.awt.BorderLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JPanel;

/** Tela "Mídias do evento": associação, consulta e exclusão de imagens e vídeos (autor). */
public class MidiasDialog extends JDialog {

    private final GaleriaMidiasPanel galeria;

    public MidiasDialog(Window pai, ContextoTela ctx, Evento evento) {
        super(pai, "Mídias do evento", ModalityType.APPLICATION_MODAL);
        galeria = new GaleriaMidiasPanel(ctx, evento.getId(), true);
        galeria.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(Tema.cabecalho("Mídias: " + evento.getNome(), Formatos.data(evento.getData()) + " - "
                + evento.getLocal(), Icones.IMAGEM), BorderLayout.NORTH);
        raiz.add(galeria, BorderLayout.CENTER);
        setContentPane(raiz);
        pack();
        setLocationRelativeTo(pai);
    }

    public GaleriaMidiasPanel getGaleria() {
        return galeria;
    }
}
