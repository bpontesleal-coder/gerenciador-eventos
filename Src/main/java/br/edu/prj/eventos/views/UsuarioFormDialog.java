package br.edu.prj.eventos.views;

import br.edu.prj.eventos.controllers.Resposta;
import br.edu.prj.eventos.entities.Perfil;
import br.edu.prj.eventos.entities.Usuario;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** Tela "Cadastro de usuário" (inclusão e edição). */
public class UsuarioFormDialog extends JDialog {

    private final ContextoTela ctx;
    private final Usuario original;
    private final JTextField nome = Tema.comNome(new JTextField(24), "campoNomeUsuario");
    private final JTextField login = Tema.comNome(new JTextField(16), "campoLoginUsuario");
    private final JPasswordField senha = Tema.comNome(new JPasswordField(16), "campoSenhaUsuario");
    private final JComboBox<Perfil> perfil = Tema.comNome(new JComboBox<>(Perfil.values()), "campoPerfil");
    private final JCheckBox ativo = Tema.comNome(new JCheckBox("Conta ativa", true), "campoAtivo");
    private final JButton salvar = Tema.comNome(Tema.botaoPrimario("Salvar", Icones.SALVAR), "botaoSalvarUsuario");
    private boolean salvo;

    public UsuarioFormDialog(Window pai, ContextoTela ctx, Usuario usuario) {
        super(pai, usuario == null ? "Novo usuário" : "Editar usuário", ModalityType.APPLICATION_MODAL);
        this.ctx = ctx;
        this.original = usuario;

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;
        int y = 0;
        y = linha(form, c, y, "Nome*:", nome);
        y = linha(form, c, y, "Login*:", login);
        if (usuario == null) {
            y = linha(form, c, y, "Senha*:", senha);
        }
        y = linha(form, c, y, "Perfil*:", perfil);
        if (usuario != null) {
            linha(form, c, y, "", ativo);
            nome.setText(usuario.getNome());
            login.setText(usuario.getLogin());
            perfil.setSelectedItem(usuario.getPerfil());
            ativo.setSelected(usuario.isAtivo());
        }

        JButton cancelar = Tema.botao("Cancelar", Icones.CANCELAR);
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(cancelar);
        botoes.add(salvar);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(Tema.cabecalho(getTitle(), "Campos com * são obrigatórios", Icones.USUARIO), BorderLayout.NORTH);
        raiz.add(form, BorderLayout.CENTER);
        raiz.add(botoes, BorderLayout.SOUTH);
        setContentPane(raiz);
        getRootPane().setDefaultButton(salvar);

        salvar.addActionListener(e -> salvar());
        cancelar.addActionListener(e -> dispose());
        pack();
        setLocationRelativeTo(pai);
    }

    private static int linha(JPanel p, GridBagConstraints c, int y, String rotulo, java.awt.Component campo) {
        c.gridx = 0;
        c.gridy = y;
        p.add(new JLabel(rotulo), c);
        c.gridx = 1;
        p.add(campo, c);
        return y + 1;
    }

    private void salvar() {
        Long id = original == null ? null : original.getId();
        Resposta<Usuario> r = ctx.usuarios().salvar(id, nome.getText(), login.getText(),
                senha.getPassword(), (Perfil) perfil.getSelectedItem(), ativo.isSelected());
        if (r.isSucesso()) {
            salvo = true;
            ctx.mensagens().info(this, r.getMensagem());
            dispose();
        } else {
            ctx.mensagens().erro(this, r.getMensagem());
        }
    }

    public boolean isSalvo() {
        return salvo;
    }
}
