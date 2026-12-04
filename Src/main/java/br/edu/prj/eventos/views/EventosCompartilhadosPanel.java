package br.edu.prj.eventos.views;

import br.edu.prj.eventos.controllers.Resposta;
import br.edu.prj.eventos.entities.Evento;
import br.edu.prj.eventos.entities.FiltroEvento;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;

/** Tela "Eventos compartilhados" (visualizador): somente eventos recebidos. */
public class EventosCompartilhadosPanel extends JPanel {

    private final ContextoTela ctx;
    private final FiltroEventosPanel filtros;
    private final EventoTableModel modelo = new EventoTableModel();
    private final JTable tabela = Tema.comNome(new JTable(modelo), "tabelaCompartilhados");

    public EventosCompartilhadosPanel(ContextoTela ctx) {
        super(new BorderLayout(8, 8));
        this.ctx = ctx;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        filtros = new FiltroEventosPanel(true, ctx.mensagens(), this::carregar);
        Tema.estilizarTabela(tabela);
        tabela.getColumnModel().getColumn(0).setMaxWidth(60);

        JButton detalhes = Tema.comNome(Tema.botaoPrimario("Ver detalhes e mídias", Icones.DETALHES),
                "botaoDetalhesCompartilhado");
        JButton atualizar = Tema.botao("Atualizar", Icones.ATUALIZAR);
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        botoes.add(detalhes);
        botoes.add(atualizar);

        JPanel cartaoFiltros = Tema.cartao(new BorderLayout());
        cartaoFiltros.add(filtros);
        add(cartaoFiltros, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(botoes, BorderLayout.SOUTH);

        detalhes.addActionListener(e -> abrirDetalhes());
        atualizar.addActionListener(e -> carregar());
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    abrirDetalhes();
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
        Resposta<List<Evento>> r = ctx.eventos().listarCompartilhadosComigo(f);
        if (r.isSucesso()) {
            modelo.setDados(r.getDados());
        } else {
            ctx.mensagens().erro(this, r.getMensagem());
        }
    }

    private void abrirDetalhes() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            ctx.mensagens().erro(this, "Selecione um evento.");
            return;
        }
        Evento ev = modelo.get(tabela.convertRowIndexToModel(linha));
        DetalhesEventoDialog.abrir(SwingUtilities.getWindowAncestor(this), ctx, ev.getId());
        carregar(); // se o acesso tiver sido revogado, o evento some da lista
    }

    public JTable getTabela() {
        return tabela;
    }
}
