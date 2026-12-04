package br.edu.prj.eventos.views;

import br.edu.prj.eventos.entities.FiltroEvento;
import br.edu.prj.eventos.entities.FiltroEvento.Ordenacao;
import java.awt.FlowLayout;
import java.text.ParseException;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.text.MaskFormatter;

/** Filtros de eventos reutilizados por "Meus eventos" e "Eventos compartilhados". */
public class FiltroEventosPanel extends JPanel {

    private final Mensagens mensagens;
    private final JTextField nome = Tema.comNome(Tema.campo(new JTextField(11), "Nome do evento", Icones.BUSCAR), "filtroNomeEvento");
    private final JTextField local = Tema.comNome(Tema.campo(new JTextField(9), "Local", null), "filtroLocalEvento");
    private final JTextField autor = Tema.comNome(Tema.campo(new JTextField(9), "Autor", Icones.USUARIO), "filtroAutorEvento");
    private final JFormattedTextField dataDe = campoData("filtroDataDe");
    private final JFormattedTextField dataAte = campoData("filtroDataAte");
    private final JComboBox<Ordenacao> ordem = Tema.comNome(new JComboBox<>(Ordenacao.values()), "filtroOrdenacao");

    public FiltroEventosPanel(boolean mostrarAutor, Mensagens mensagens, Runnable aoBuscar) {
        super(new FlowLayout(FlowLayout.LEFT, 6, 4));
        this.mensagens = mensagens;
        setOpaque(false);
        add(Tema.tituloSecao("Filtros", Icones.FILTRO));
        add(nome);
        add(local);
        if (mostrarAutor) {
            add(autor);
        }
        add(new JLabel("Data de"));
        add(dataDe);
        add(new JLabel("até"));
        add(dataAte);
        add(new JLabel("Ordenar por"));
        add(ordem);
        JButton buscar = Tema.comNome(Tema.botao("Buscar", Icones.BUSCAR), "botaoBuscarEventos");
        JButton limpar = Tema.comNome(Tema.botao("Limpar", Icones.LIMPAR), "botaoLimparFiltros");
        add(buscar);
        add(limpar);

        buscar.addActionListener(e -> aoBuscar.run());
        nome.addActionListener(e -> aoBuscar.run());
        local.addActionListener(e -> aoBuscar.run());
        autor.addActionListener(e -> aoBuscar.run());
        ordem.addActionListener(e -> aoBuscar.run());
        limpar.addActionListener(e -> {
            nome.setText("");
            local.setText("");
            autor.setText("");
            dataDe.setValue(null);
            dataAte.setValue(null);
            ordem.setSelectedItem(Ordenacao.DATA);
            aoBuscar.run();
        });
    }

    /** Campo de data com máscara dd/mm/aaaa. */
    public static JFormattedTextField campoData(String nomeComponente) {
        try {
            MaskFormatter mascara = new MaskFormatter("##/##/####");
            mascara.setPlaceholderCharacter('_');
            JFormattedTextField campo = new JFormattedTextField(mascara);
            campo.setColumns(8);
            campo.setName(nomeComponente);
            campo.setFocusLostBehavior(JFormattedTextField.COMMIT);
            return campo;
        } catch (ParseException e) {
            // a máscara é uma constante válida; só cai aqui por erro de programação
            throw new IllegalStateException("Máscara de data inválida", e);
        }
    }

    /** Monta o filtro; retorna null e avisa se alguma data estiver inválida. */
    public FiltroEvento getFiltro() {
        FiltroEvento f = new FiltroEvento();
        f.setNome(nome.getText());
        f.setLocal(local.getText());
        f.setAutor(autor.getText());
        if (!Formatos.vazio(dataDe.getText())) {
            f.setDataInicio(Formatos.data(dataDe.getText()));
            if (f.getDataInicio() == null) {
                mensagens.erro(this, "Data inicial inválida. Use dd/mm/aaaa.");
                return null;
            }
        }
        if (!Formatos.vazio(dataAte.getText())) {
            f.setDataFim(Formatos.data(dataAte.getText()));
            if (f.getDataFim() == null) {
                mensagens.erro(this, "Data final inválida. Use dd/mm/aaaa.");
                return null;
            }
        }
        f.setOrdenacao((Ordenacao) ordem.getSelectedItem());
        return f;
    }

    public JTextField getCampoNome() {
        return nome;
    }

    public JComboBox<Ordenacao> getOrdem() {
        return ordem;
    }
}
