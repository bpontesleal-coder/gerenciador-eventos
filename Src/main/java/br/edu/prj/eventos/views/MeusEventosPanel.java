package br.edu.prj.eventos.views;

import br.edu.prj.eventos.controllers.BackupController;
import br.edu.prj.eventos.controllers.Resposta;
import br.edu.prj.eventos.dto.ResultadoImportacao;
import br.edu.prj.eventos.entities.Evento;
import br.edu.prj.eventos.entities.FiltroEvento;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Tela "Meus eventos" (autor): consulta e gerenciamento dos próprios eventos. */
public class MeusEventosPanel extends JPanel {

    private final ContextoTela ctx;
    private final FiltroEventosPanel filtros;
    private final EventoTableModel modelo = new EventoTableModel();
    private final JTable tabela = Tema.comNome(new JTable(modelo), "tabelaMeusEventos");

    public MeusEventosPanel(ContextoTela ctx) {
        super(new BorderLayout(8, 8));
        this.ctx = ctx;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        filtros = new FiltroEventosPanel(false, ctx.mensagens(), this::carregar);

        Tema.estilizarTabela(tabela);
        tabela.getColumnModel().getColumn(0).setMaxWidth(60);
        tabela.removeColumn(tabela.getColumnModel().getColumn(4)); // o autor é sempre o próprio usuário

        JButton novo = Tema.comNome(Tema.botaoPrimario("Novo evento", Icones.ADICIONAR), "botaoNovoEvento");
        JButton editar = Tema.comNome(Tema.botao("Editar", Icones.EDITAR), "botaoEditarEvento");
        JButton excluir = Tema.comNome(Tema.botao("Excluir", Icones.EXCLUIR), "botaoExcluirEvento");
        JButton midias = Tema.comNome(Tema.botao("Mídias", Icones.IMAGEM), "botaoMidias");
        JButton compartilhar = Tema.comNome(Tema.botao("Compartilhar", Icones.COMPARTILHAR), "botaoCompartilhar");
        JButton detalhes = Tema.comNome(Tema.botao("Detalhes", Icones.DETALHES), "botaoDetalhes");
        JButton exportar = Tema.comNome(Tema.botao("Exportar", Icones.EXPORTAR), "botaoExportar");
        JButton importar = Tema.comNome(Tema.botao("Importar", Icones.IMPORTAR), "botaoImportar");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        for (JButton b : new JButton[]{novo, editar, excluir, midias, compartilhar, detalhes, exportar, importar}) {
            botoes.add(b);
        }

        JPanel cartaoFiltros = Tema.cartao(new BorderLayout());
        cartaoFiltros.add(filtros);
        add(cartaoFiltros, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(botoes, BorderLayout.SOUTH);

        novo.addActionListener(e -> abrirFormulario(null));
        editar.addActionListener(e -> comSelecionado(this::abrirFormulario));
        excluir.addActionListener(e -> comSelecionado(this::excluir));
        midias.addActionListener(e -> comSelecionado(ev -> {
            new MidiasDialog(janela(), ctx, ev).setVisible(true);
        }));
        compartilhar.addActionListener(e -> comSelecionado(ev -> {
            new CompartilhamentoDialog(janela(), ctx, ev).setVisible(true);
        }));
        detalhes.addActionListener(e -> comSelecionado(ev -> DetalhesEventoDialog.abrir(janela(), ctx, ev.getId())));
        exportar.addActionListener(e -> exportar());
        importar.addActionListener(e -> importar());
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    comSelecionado(ev -> DetalhesEventoDialog.abrir(janela(), ctx, ev.getId()));
                }
            }
        });
        carregar();
    }

    public void carregar() {
        FiltroEvento f = filtros.getFiltro();
        if (f == null) {
            return;
        }
        Resposta<List<Evento>> r = ctx.eventos().listarMeus(f);
        if (r.isSucesso()) {
            modelo.setDados(r.getDados());
        } else {
            ctx.mensagens().erro(this, r.getMensagem());
        }
    }

    private Window janela() {
        return SwingUtilities.getWindowAncestor(this);
    }

    private void comSelecionado(java.util.function.Consumer<Evento> acao) {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            ctx.mensagens().erro(this, "Selecione um evento na tabela.");
            return;
        }
        acao.accept(modelo.get(tabela.convertRowIndexToModel(linha)));
    }

    private void abrirFormulario(Evento ev) {
        EventoFormDialog d = new EventoFormDialog(janela(), ctx, ev);
        d.setVisible(true);
        if (d.getSalvo() != null) {
            carregar();
        }
    }

    private void excluir(Evento ev) {
        if (!ctx.mensagens().confirmar(this, "Excluir o evento \"" + ev.getNome()
                + "\"?\nTodas as mídias e compartilhamentos dele também serão removidos.")) {
            return;
        }
        Resposta<Void> r = ctx.eventos().excluir(ev.getId());
        if (r.isSucesso()) {
            carregar();
        } else {
            ctx.mensagens().erro(this, r.getMensagem());
        }
    }

    private JFileChooser seletorBackup() {
        JFileChooser fc = new JFileChooser();
        fc.addChoosableFileFilter(new FileNameExtensionFilter("JSON - texto (*.json)", "json"));
        fc.addChoosableFileFilter(new FileNameExtensionFilter("Binário do sistema (*.gev)", "gev"));
        fc.setAcceptAllFileFilterUsed(false);
        return fc;
    }

    private void exportar() {
        JFileChooser fc = seletorBackup();
        fc.setSelectedFile(new File("meus-eventos.json"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File destino = fc.getSelectedFile();
        String ext = ((FileNameExtensionFilter) fc.getFileFilter()).getExtensions()[0];
        if (!destino.getName().toLowerCase().endsWith("." + ext)) {
            destino = new File(destino.getParentFile(), destino.getName() + "." + ext);
        }
        if (destino.exists() && !ctx.mensagens().confirmar(this, "O arquivo já existe. Substituir?")) {
            return;
        }
        Resposta<Integer> r = ctx.backup().exportar(destino);
        if (r.isSucesso()) {
            ctx.mensagens().info(this, r.getDados() + " evento(s) exportado(s) para\n" + destino.getAbsolutePath()
                    + "\nFormato: " + BackupController.formatoDoArquivo(destino));
        } else {
            ctx.mensagens().erro(this, r.getMensagem());
        }
    }

    private void importar() {
        JFileChooser fc = seletorBackup();
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Resposta<ResultadoImportacao> r = ctx.backup().importar(fc.getSelectedFile());
        if (r.isSucesso()) {
            ctx.mensagens().info(this, r.getDados().resumo());
            carregar();
        } else {
            ctx.mensagens().erro(this, r.getMensagem());
        }
    }

    public JTable getTabela() {
        return tabela;
    }

    public FiltroEventosPanel getFiltros() {
        return filtros;
    }
}
