package br.edu.prj.eventos.views;

import br.edu.prj.eventos.controllers.Resposta;
import br.edu.prj.eventos.entities.Usuario;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;

/** Tela "Minha conta": dados do usuário (somente leitura) e troca da própria senha. */
public class MinhaContaDialog extends JDialog {

    private final ContextoTela ctx;
    private final JPasswordField atual = Tema.comNome(new JPasswordField(16), "campoSenhaAtual");
    private final JPasswordField nova = Tema.comNome(new JPasswordField(16), "campoNovaSenha");
    private final JPasswordField confirma = Tema.comNome(new JPasswordField(16), "campoConfirmaSenha");

    public MinhaContaDialog(Window pai, ContextoTela ctx) {
        super(pai, "Minha conta", ModalityType.APPLICATION_MODAL);
        this.ctx = ctx;
        Usuario u = ctx.login().getUsuarioLogado();

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;
        Object[][] linhas = {
            {"Nome:", new JLabel(u.getNome())},
            {"Login:", new JLabel(u.getLogin())},
            {"Perfil:", new JLabel(u.getPerfil().getDescricao() + " (somente o administrador altera)")},
            {"Senha atual:", atual},
            {"Nova senha:", nova},
            {"Confirmar nova senha:", confirma},
        };
        for (int i = 0; i < linhas.length; i++) {
            c.gridx = 0; c.gridy = i;
            form.add(new JLabel((String) linhas[i][0]), c);
            c.gridx = 1;
            form.add((java.awt.Component) linhas[i][1], c);
        }

        JButton salvar = Tema.comNome(Tema.botaoPrimario("Alterar senha", Icones.CHAVE), "botaoAlterarSenha");
        JButton fechar = Tema.comNome(Tema.botao("Fechar", Icones.CANCELAR), "botaoFecharConta");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(fechar);
        botoes.add(salvar);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(Tema.cabecalho("Minha conta", "Senha: mín. 6 caracteres, com letra e número", Icones.USUARIO),
                BorderLayout.NORTH);
        raiz.add(form, BorderLayout.CENTER);
        raiz.add(botoes, BorderLayout.SOUTH);
        setContentPane(raiz);

        salvar.addActionListener(e -> alterar());
        fechar.addActionListener(e -> dispose());
        pack();
        setLocationRelativeTo(pai);
    }

    private void alterar() {
        Resposta<Void> r = ctx.login().alterarMinhaSenha(atual.getPassword(), nova.getPassword(),
                confirma.getPassword());
        atual.setText("");
        nova.setText("");
        confirma.setText("");
        if (r.isSucesso()) {
            ctx.mensagens().info(this, r.getMensagem());
            dispose();
        } else {
            ctx.mensagens().erro(this, r.getMensagem());
        }
    }
}
