package br.edu.prj.eventos.views;

import br.edu.prj.eventos.controllers.Resposta;
import br.edu.prj.eventos.entities.Evento;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/** Tela "Detalhes do evento": dados completos, imagens e reprodução de vídeos. */
public class DetalhesEventoDialog extends JDialog {

    private final GaleriaMidiasPanel galeria;

    private DetalhesEventoDialog(Window pai, ContextoTela ctx, Evento ev) {
        super(pai, "Detalhes do evento", ModalityType.APPLICATION_MODAL);
        JPanel dados = new JPanel(new GridBagLayout());
        dados.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 4, 3, 4);
        c.anchor = GridBagConstraints.NORTHWEST;
        int y = 0;
        y = linha(dados, c, y, "Data:", new JLabel(Formatos.data(ev.getData())));
        y = linha(dados, c, y, "Local:", new JLabel(ev.getLocal()));
        y = linha(dados, c, y, "Autor:", new JLabel(ev.getAutorNome()));
        JTextArea desc = new JTextArea(ev.getDescricao() == null ? "(sem descrição)" : ev.getDescricao(), 3, 50);
        desc.setEditable(false);
        desc.setLineWrap(true);
        desc.setWrapStyleWord(true);
        linha(dados, c, y, "Descrição:", new JScrollPane(desc));

        galeria = new GaleriaMidiasPanel(ctx, ev.getId(), false);
        galeria.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));

        JPanel corpo = new JPanel(new BorderLayout());
        corpo.add(dados, BorderLayout.NORTH);
        corpo.add(galeria, BorderLayout.CENTER);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(Tema.cabecalho(ev.getNome(), null, Icones.EVENTO), BorderLayout.NORTH);
        raiz.add(corpo, BorderLayout.CENTER);
        setContentPane(raiz);
        pack();
        setLocationRelativeTo(pai);
    }

    private static int linha(JPanel p, GridBagConstraints c, int y, String rotulo, Component valor) {
        c.gridx = 0;
        c.gridy = y;
        JLabel l = new JLabel(rotulo);
        l.setFont(l.getFont().deriveFont(java.awt.Font.BOLD));
        l.setForeground(Tema.ROXO);
        p.add(l, c);
        c.gridx = 1;
        p.add(valor, c);
        return y + 1;
    }

    /** Busca o evento pelo controller (que confere a permissão) e abre a tela. */
    public static DetalhesEventoDialog abrir(Window pai, ContextoTela ctx, long eventoId) {
        Resposta<Evento> r = ctx.eventos().detalhar(eventoId);
        if (!r.isSucesso()) {
            ctx.mensagens().erro(pai, r.getMensagem());
            return null;
        }
        DetalhesEventoDialog d = new DetalhesEventoDialog(pai, ctx, r.getDados());
        d.setVisible(true);
        return d;
    }

    public GaleriaMidiasPanel getGaleria() {
        return galeria;
    }
}
