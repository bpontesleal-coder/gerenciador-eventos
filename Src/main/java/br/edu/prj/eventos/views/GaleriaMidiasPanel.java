package br.edu.prj.eventos.views;

import br.edu.prj.eventos.controllers.MidiaController;
import br.edu.prj.eventos.controllers.Resposta;
import br.edu.prj.eventos.entities.Midia;
import br.edu.prj.eventos.entities.TipoMidia;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Galeria de imagens (miniaturas) e lista de vídeos de um evento.
 * Usada em "Mídias do evento" (autor, com inclusão/remoção) e em "Detalhes" (somente leitura).
 */
public class GaleriaMidiasPanel extends JPanel {

    private final ContextoTela ctx;
    private final long eventoId;
    private final DefaultListModel<Midia> imagens = new DefaultListModel<>();
    private final DefaultListModel<Midia> videos = new DefaultListModel<>();
    private final JList<Midia> listaImagens = Tema.comNome(new JList<>(imagens), "listaImagens");
    private final JList<Midia> listaVideos = Tema.comNome(new JList<>(videos), "listaVideos");
    private final Map<Long, ImageIcon> miniaturas = new HashMap<>();
    private final Icon iconeVideo = Icones.VIDEO.tamanho(22);

    public GaleriaMidiasPanel(ContextoTela ctx, long eventoId, boolean editavel) {
        super(new BorderLayout(6, 6));
        this.ctx = ctx;
        this.eventoId = eventoId;

        listaImagens.setLayoutOrientation(JList.HORIZONTAL_WRAP);
        listaImagens.setVisibleRowCount(-1);
        listaImagens.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaImagens.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean sel, boolean foco) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(l, v, i, sel, foco);
                Midia m = (Midia) v;
                lbl.setIcon(miniaturas.get(m.getId()));
                lbl.setText(m.getNomeArquivo());
                lbl.setVerticalTextPosition(JLabel.BOTTOM);
                lbl.setHorizontalTextPosition(JLabel.CENTER);
                lbl.setPreferredSize(new Dimension(150, 140));
                lbl.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
                return lbl;
            }
        });
        listaVideos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaVideos.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean sel, boolean foco) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(l, v, i, sel, foco);
                Midia m = (Midia) v;
                lbl.setIcon(iconeVideo);
                lbl.setText(m.getNomeArquivo() + "  (" + Formatos.tamanho(m.getTamanho()) + ")");
                return lbl;
            }
        });

        JScrollPane spImg = new JScrollPane(listaImagens);
        spImg.setBorder(BorderFactory.createTitledBorder("Imagens (duplo clique para ampliar)"));
        spImg.setPreferredSize(new Dimension(640, 320));
        JScrollPane spVid = new JScrollPane(listaVideos);
        spVid.setBorder(BorderFactory.createTitledBorder("Vídeos (duplo clique para reproduzir)"));
        spVid.setPreferredSize(new Dimension(640, 120));
        JPanel centro = new JPanel(new BorderLayout(4, 4));
        centro.add(spImg, BorderLayout.CENTER);
        centro.add(spVid, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton ampliar = Tema.comNome(Tema.botao("Ampliar imagem", Icones.IMAGEM), "botaoAmpliar");
        JButton reproduzir = Tema.comNome(Tema.botao("Reproduzir vídeo", Icones.PLAY), "botaoReproduzir");
        if (editavel) {
            JButton adicionar = Tema.comNome(Tema.botaoPrimario("Adicionar mídias", Icones.ADICIONAR),
                    "botaoAdicionarMidia");
            JButton remover = Tema.comNome(Tema.botao("Remover selecionada", Icones.EXCLUIR), "botaoRemoverMidia");
            botoes.add(adicionar);
            botoes.add(remover);
            adicionar.addActionListener(e -> adicionar());
            remover.addActionListener(e -> remover());
        }
        botoes.add(ampliar);
        botoes.add(reproduzir);
        JLabel formatos = new JLabel("<html><small>Imagens: jpg, png, gif, bmp (até 10 MB) | "
                + "Vídeos: mp4 e m4v no player interno; mov, avi, mkv e webm no reprodutor do sistema (até 50 MB)</small></html>");
        JPanel sul = new JPanel(new GridLayout(2, 1));
        sul.add(botoes);
        sul.add(formatos);
        add(sul, BorderLayout.SOUTH);

        ampliar.addActionListener(e -> ampliar());
        reproduzir.addActionListener(e -> reproduzir());
        listaImagens.addMouseListener(cliqueDuplo(this::ampliar));
        listaVideos.addMouseListener(cliqueDuplo(this::reproduzir));
        listaImagens.addListSelectionListener(e -> {
            if (!listaImagens.isSelectionEmpty()) {
                listaVideos.clearSelection();
            }
        });
        listaVideos.addListSelectionListener(e -> {
            if (!listaVideos.isSelectionEmpty()) {
                listaImagens.clearSelection();
            }
        });
        carregar();
    }

    private static MouseAdapter cliqueDuplo(Runnable acao) {
        return new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    acao.run();
                }
            }
        };
    }

    public final void carregar() {
        imagens.clear();
        videos.clear();
        Resposta<List<Midia>> r = ctx.midias().listar(eventoId, null);
        if (!r.isSucesso()) {
            ctx.mensagens().erro(this, r.getMensagem());
            return;
        }
        for (Midia m : r.getDados()) {
            if (m.getTipo() == TipoMidia.IMAGEM) {
                miniaturas.computeIfAbsent(m.getId(), this::gerarMiniatura);
                imagens.addElement(m);
            } else {
                videos.addElement(m);
            }
        }
    }

    private ImageIcon gerarMiniatura(long midiaId) {
        BufferedImage img = lerImagem(midiaId);
        if (img == null) {
            return null;
        }
        double escala = Math.min(130.0 / img.getWidth(), 100.0 / img.getHeight());
        int w = Math.max(1, (int) (img.getWidth() * escala));
        int h = Math.max(1, (int) (img.getHeight() * escala));
        return new ImageIcon(img.getScaledInstance(w, h, Image.SCALE_SMOOTH));
    }

    private BufferedImage lerImagem(long midiaId) {
        Resposta<Midia> r = ctx.midias().abrir(midiaId);
        if (!r.isSucesso()) {
            return null;
        }
        try {
            return ImageIO.read(new ByteArrayInputStream(r.getDados().getConteudo()));
        } catch (IOException e) {
            return null;
        }
    }

    private void adicionar() {
        JFileChooser fc = new JFileChooser();
        fc.setMultiSelectionEnabled(true);
        fc.setFileFilter(new FileNameExtensionFilter("Imagens e vídeos", MidiaController.extensoesAceitas()));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        adicionarArquivos(fc.getSelectedFiles());
    }

    /** Separado do seletor de arquivos para poder ser usado nos testes E2E. */
    public void adicionarArquivos(File[] arquivos) {
        Resposta<List<String>> r = ctx.midias().adicionar(eventoId, arquivos);
        String msg = r.getMensagem();
        if (!r.getDados().isEmpty()) {
            msg += "\n\nNão foram adicionados:\n - " + String.join("\n - ", r.getDados());
            ctx.mensagens().erro(this, msg);
        } else {
            ctx.mensagens().info(this, msg);
        }
        carregar();
    }

    private Midia selecionada() {
        Midia m = listaImagens.getSelectedValue();
        if (m == null) {
            m = listaVideos.getSelectedValue();
        }
        if (m == null) {
            ctx.mensagens().erro(this, "Selecione uma imagem ou um vídeo.");
        }
        return m;
    }

    private void remover() {
        Midia m = selecionada();
        if (m == null) {
            return;
        }
        if (!ctx.mensagens().confirmar(this, "Remover a mídia \"" + m.getNomeArquivo() + "\" do evento?")) {
            return;
        }
        Resposta<Void> r = ctx.midias().remover(m.getId());
        if (r.isSucesso()) {
            miniaturas.remove(m.getId());
            carregar();
        } else {
            ctx.mensagens().erro(this, r.getMensagem());
        }
    }

    private void ampliar() {
        Midia m = listaImagens.getSelectedValue();
        if (m == null) {
            ctx.mensagens().erro(this, "Selecione uma imagem.");
            return;
        }
        BufferedImage img = lerImagem(m.getId());
        if (img == null) {
            ctx.mensagens().erro(this, "Não foi possível abrir a imagem.");
            return;
        }
        new ImagemDialog(SwingUtilities.getWindowAncestor(this), m.getNomeArquivo(), img).setVisible(true);
    }

    private void reproduzir() {
        Midia sel = listaVideos.getSelectedValue();
        if (sel == null) {
            ctx.mensagens().erro(this, "Selecione um vídeo.");
            return;
        }
        Resposta<Midia> r = ctx.midias().abrir(sel.getId());
        if (!r.isSucesso()) {
            ctx.mensagens().erro(this, r.getMensagem());
            return;
        }
        String erro = ReprodutorVideo.reproduzir(SwingUtilities.getWindowAncestor(this), r.getDados());
        if (erro != null) {
            ctx.mensagens().erro(this, erro);
        }
    }

    public int getQuantidadeImagens() {
        return imagens.size();
    }

    public int getQuantidadeVideos() {
        return videos.size();
    }
}
