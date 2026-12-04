package br.edu.prj.eventos.views;

import br.edu.prj.eventos.controllers.Resposta;
import br.edu.prj.eventos.entities.Evento;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/** Tela "Cadastro de evento" (inclusão e edição). */
public class EventoFormDialog extends JDialog {

    private final ContextoTela ctx;
    private final Evento original;
    private final JTextField nome = Tema.comNome(new JTextField(28), "campoNomeEvento");
    private final JFormattedTextField data = FiltroEventosPanel.campoData("campoDataEvento");
    private final JTextField local = Tema.comNome(new JTextField(28), "campoLocalEvento");
    private final JTextArea descricao = Tema.comNome(new JTextArea(5, 28), "campoDescricaoEvento");
    private final JButton salvar = Tema.comNome(Tema.botaoPrimario("Salvar", Icones.SALVAR), "botaoSalvarEvento");
    private Evento salvo;

    public EventoFormDialog(Window pai, ContextoTela ctx, Evento evento) {
        super(pai, evento == null ? "Novo evento" : "Editar evento", ModalityType.APPLICATION_MODAL);
        this.ctx = ctx;
        this.original = evento;
        descricao.setLineWrap(true);
        descricao.setWrapStyleWord(true);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.NORTHWEST;
        c.gridx = 0; c.gridy = 0; form.add(new JLabel("Nome*:"), c);
        c.gridx = 1; form.add(nome, c);
        c.gridx = 0; c.gridy = 1; form.add(new JLabel("Data* (dd/mm/aaaa):"), c);
        c.gridx = 1; form.add(data, c);
        c.gridx = 0; c.gridy = 2; form.add(new JLabel("Local*:"), c);
        c.gridx = 1; form.add(local, c);
        c.gridx = 0; c.gridy = 3; form.add(new JLabel("Descrição:"), c);
        c.gridx = 1; form.add(new JScrollPane(descricao), c);

        if (evento != null) {
            nome.setText(evento.getNome());
            data.setText(Formatos.data(evento.getData()));
            local.setText(evento.getLocal());
            descricao.setText(evento.getDescricao());
        }

        JButton cancelar = Tema.botao("Cancelar", Icones.CANCELAR);
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(cancelar);
        botoes.add(salvar);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(Tema.cabecalho(getTitle(), "O autor será você (usuário autenticado)", Icones.EVENTO),
                BorderLayout.NORTH);
        raiz.add(form, BorderLayout.CENTER);
        raiz.add(botoes, BorderLayout.SOUTH);
        setContentPane(raiz);

        salvar.addActionListener(e -> salvar());
        cancelar.addActionListener(e -> dispose());
        pack();
        setLocationRelativeTo(pai);
    }

    private void salvar() {
        LocalDate d = Formatos.data(data.getText());
        if (d == null) {
            ctx.mensagens().erro(this, "Informe uma data válida no formato dd/mm/aaaa.");
            return;
        }
        Evento dados = new Evento(nome.getText(), d, local.getText(), descricao.getText());
        Long id = original == null ? null : original.getId();
        Resposta<Evento> r = ctx.eventos().salvar(id, dados);
        if (r.isSucesso()) {
            salvo = r.getDados();
            ctx.mensagens().info(this, r.getMensagem());
            dispose();
        } else {
            ctx.mensagens().erro(this, r.getMensagem());
        }
    }

    public Evento getSalvo() {
        return salvo;
    }
}
