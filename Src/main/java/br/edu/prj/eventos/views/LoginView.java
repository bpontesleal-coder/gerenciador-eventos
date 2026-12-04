package br.edu.prj.eventos.views;

import br.edu.prj.eventos.controllers.Resposta;
import br.edu.prj.eventos.entities.Usuario;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

/** Tela de login: identificação e autenticação. */
public class LoginView extends JFrame {

    private final ContextoTela ctx;
    private final JTextField campoLogin = Tema.comNome(Tema.campo(new JTextField(20), "Login", Icones.USUARIO), "campoLogin");
    private final JPasswordField campoSenha = Tema.comNome(Tema.campo(new JPasswordField(20), "Senha", Icones.SENHA), "campoSenha");
    private final JButton botaoEntrar = Tema.comNome(Tema.botaoPrimario("Entrar", Icones.CHAVE), "botaoEntrar");
    private MainView janelaPrincipal;

    public LoginView(ContextoTela ctx) {
        super("Gerenciador de Eventos - Login");
        this.ctx = ctx;
        setIconImages(Tema.iconesJanela());
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(painelMarca(), BorderLayout.WEST);
        raiz.add(painelFormulario(), BorderLayout.CENTER);
        setContentPane(raiz);

        getRootPane().setDefaultButton(botaoEntrar);
        botaoEntrar.addActionListener(e -> entrar());
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private JPanel painelMarca() {
        JPanel marca = new Tema.PainelDegrade(new GridBagLayout());
        marca.setPreferredSize(new Dimension(280, 360));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new Insets(6, 20, 6, 20);
        marca.add(new JLabel(Tema.iconeApp(96)), c);
        JLabel nome = new JLabel("<html><center>Gerenciador<br>de Eventos</center></html>", SwingConstants.CENTER);
        nome.setFont(nome.getFont().deriveFont(Font.BOLD, 24f));
        nome.setForeground(Color.WHITE);
        marca.add(nome, c);
        JLabel slogan = new JLabel("<html><center>Organize, guarde e compartilhe<br>seus momentos</center></html>",
                SwingConstants.CENTER);
        slogan.setForeground(Tema.TEXTO_CLARO);
        marca.add(slogan, c);
        return marca;
    }

    private JPanel painelFormulario() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(30, 36, 30, 36));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 0, 6, 0);

        JLabel titulo = new JLabel("Bem-vindo(a)");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 22f));
        titulo.setForeground(Tema.ROXO_ESCURO);
        form.add(titulo, c);
        JLabel subtitulo = new JLabel("Entre com seu login e senha para continuar");
        subtitulo.setForeground(Tema.CINZA);
        form.add(subtitulo, c);

        c.insets = new Insets(18, 0, 4, 0);
        form.add(new JLabel("Login"), c);
        c.insets = new Insets(0, 0, 4, 0);
        form.add(campoLogin, c);
        c.insets = new Insets(10, 0, 4, 0);
        form.add(new JLabel("Senha"), c);
        c.insets = new Insets(0, 0, 4, 0);
        campoSenha.putClientProperty("JPasswordField.showRevealButton", true);
        form.add(campoSenha, c);
        c.insets = new Insets(20, 0, 0, 0);
        form.add(botaoEntrar, c);
        return form;
    }

    private void entrar() {
        Resposta<Usuario> r = ctx.login().entrar(campoLogin.getText(), campoSenha.getPassword());
        campoSenha.setText("");
        if (!r.isSucesso()) {
            ctx.mensagens().erro(this, r.getMensagem());
            return;
        }
        janelaPrincipal = new MainView(ctx, this);
        janelaPrincipal.setVisible(true);
        setVisible(false);
    }

    /** Chamado ao sair da conta: volta para o login. */
    public void voltar() {
        janelaPrincipal = null;
        campoLogin.setText("");
        setVisible(true);
        campoLogin.requestFocusInWindow();
    }

    public MainView getJanelaPrincipal() {
        return janelaPrincipal;
    }
}
