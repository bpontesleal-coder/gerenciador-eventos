package br.edu.prj.eventos.views;

import br.edu.prj.eventos.controllers.Resposta;
import br.edu.prj.eventos.entities.Compartilhamento;
import br.edu.prj.eventos.entities.Evento;
import br.edu.prj.eventos.entities.Usuario;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.AbstractTableModel;

/** Tela "Compartilhamento": concessão e revogação do acesso de visualizadores. */
public class CompartilhamentoDialog extends JDialog {

    private final ContextoTela ctx;
    private final Evento evento;
    private final JComboBox<Usuario> visualizadores = Tema.comNome(new JComboBox<>(), "comboVisualizadores");
    private final ModeloAutorizados modelo = new ModeloAutorizados();
    private final JTable tabela = Tema.comNome(new JTable(modelo), "tabelaAutorizados");

    public CompartilhamentoDialog(Window pai, ContextoTela ctx, Evento evento) {
        super(pai, "Compartilhamento", ModalityType.APPLICATION_MODAL);
        this.ctx = ctx;
        this.evento = evento;

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topo.setBorder(BorderFactory.createTitledBorder("Conceder acesso"));
        topo.add(new JLabel("Visualizador:"));
        topo.add(visualizadores);
        JButton compartilhar = Tema.comNome(Tema.botaoPrimario("Compartilhar", Icones.COMPARTILHAR),
                "botaoConcederAcesso");
        topo.add(compartilhar);

        Tema.estilizarTabela(tabela);
        JScrollPane sp = new JScrollPane(tabela);
        sp.setBorder(BorderFactory.createTitledBorder("Pessoas autorizadas"));

        JButton revogar = Tema.comNome(Tema.botao("Revogar acesso", Icones.REVOGAR), "botaoRevogar");
        JButton fechar = Tema.botao("Fechar", Icones.CANCELAR);
        JPanel sul = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        sul.add(revogar);
        sul.add(fechar);

        JPanel centro = new JPanel(new BorderLayout(6, 6));
        centro.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        centro.add(topo, BorderLayout.NORTH);
        centro.add(sp, BorderLayout.CENTER);
        centro.add(sul, BorderLayout.SOUTH);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(Tema.cabecalho("Compartilhar: " + evento.getNome(),
                "Sem compartilhamentos, o evento é privado", Icones.COMPARTILHAR), BorderLayout.NORTH);
        raiz.add(centro, BorderLayout.CENTER);
        setContentPane(raiz);

        compartilhar.addActionListener(e -> compartilhar());
        revogar.addActionListener(e -> revogar());
        fechar.addActionListener(e -> dispose());

        carregarVisualizadores();
        carregar();
        setSize(560, 420);
        setLocationRelativeTo(pai);
    }

    private void carregarVisualizadores() {
        Resposta<List<Usuario>> r = ctx.compartilhamentos().listarVisualizadores();
        visualizadores.removeAllItems();
        if (r.isSucesso()) {
            r.getDados().forEach(visualizadores::addItem);
        } else {
            ctx.mensagens().erro(this, r.getMensagem());
        }
    }

    private void carregar() {
        Resposta<List<Compartilhamento>> r = ctx.compartilhamentos().listarAutorizados(evento.getId());
        if (r.isSucesso()) {
            modelo.dados = r.getDados();
            modelo.fireTableDataChanged();
        } else {
            ctx.mensagens().erro(this, r.getMensagem());
        }
    }

    private void compartilhar() {
        Usuario u = (Usuario) visualizadores.getSelectedItem();
        if (u == null) {
            ctx.mensagens().erro(this, "Não há visualizadores ativos cadastrados.");
            return;
        }
        Resposta<Compartilhamento> r = ctx.compartilhamentos().compartilhar(evento.getId(), u.getId());
        if (r.isSucesso()) {
            carregar();
        } else {
            ctx.mensagens().erro(this, r.getMensagem());
        }
    }

    private void revogar() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            ctx.mensagens().erro(this, "Selecione uma pessoa autorizada.");
            return;
        }
        Compartilhamento c = modelo.dados.get(tabela.convertRowIndexToModel(linha));
        if (!ctx.mensagens().confirmar(this, "Revogar o acesso de " + c.getVisualizadorNome() + "?")) {
            return;
        }
        Resposta<Void> r = ctx.compartilhamentos().revogar(evento.getId(), c.getVisualizadorId());
        if (r.isSucesso()) {
            carregar();
        } else {
            ctx.mensagens().erro(this, r.getMensagem());
        }
    }

    private static class ModeloAutorizados extends AbstractTableModel {
        private static final String[] COLUNAS = {"Nome", "Login", "Compartilhado em"};
        private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        private List<Compartilhamento> dados = new ArrayList<>();

        @Override public int getRowCount() { return dados.size(); }
        @Override public int getColumnCount() { return COLUNAS.length; }
        @Override public String getColumnName(int c) { return COLUNAS[c]; }

        @Override
        public Object getValueAt(int l, int c) {
            Compartilhamento x = dados.get(l);
            return switch (c) {
                case 0 -> x.getVisualizadorNome();
                case 1 -> x.getVisualizadorLogin();
                default -> x.getDataCompartilhamento().format(FMT);
            };
        }
    }
}
