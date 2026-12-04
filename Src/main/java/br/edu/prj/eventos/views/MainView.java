package br.edu.prj.eventos.views;

import br.edu.prj.eventos.entities.Usuario;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.WindowConstants;

/**
 * Janela principal. As abas exibidas dependem do perfil autenticado; a proteção real
 * fica nos Services (a tela apenas mostra o que faz sentido para cada perfil).
 */
public class MainView extends JFrame {

    private final ContextoTela ctx;
    private final LoginView login;
    private final JTabbedPane abas = Tema.comNome(new JTabbedPane(), "abasPrincipais");

    public MainView(ContextoTela ctx, LoginView login) {
        super("Gerenciador de Eventos");
        this.ctx = ctx;
        this.login = login;
        Usuario u = ctx.login().getUsuarioLogado();
        setIconImages(Tema.iconesJanela());
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JPanel topo = Tema.cabecalho("Olá, " + u.getNome(),
                "Perfil: " + u.getPerfil().getDescricao() + "   •   Login: " + u.getLogin(), Icones.USUARIO);
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acoes.setOpaque(false);
        JButton conta = Tema.comNome(Tema.botaoCabecalho("Minha conta", Icones.CHAVE), "botaoMinhaConta");
        JButton sobre = Tema.comNome(Tema.botaoCabecalho("Sobre", Icones.SOBRE), "botaoSobre");
        JButton sair = Tema.comNome(Tema.botaoCabecalho("Sair", Icones.SAIR), "botaoSair");
        acoes.add(conta);
        acoes.add(sobre);
        acoes.add(sair);
        topo.add(acoes, BorderLayout.EAST);

        switch (u.getPerfil()) {
            case ADMINISTRADOR -> abas.addTab("Usuários", Icones.USUARIOS.icone(), new UsuariosPanel(ctx));
            case AUTOR -> abas.addTab("Meus eventos", Icones.EVENTO.icone(), new MeusEventosPanel(ctx));
            case VISUALIZADOR -> abas.addTab("Eventos compartilhados", Icones.COMPARTILHAR.icone(),
                    new EventosCompartilhadosPanel(ctx));
        }

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(topo, BorderLayout.NORTH);
        raiz.add(abas, BorderLayout.CENTER);
        setContentPane(raiz);

        conta.addActionListener(e -> new MinhaContaDialog(this, ctx).setVisible(true));
        sobre.addActionListener(e -> new SobreDialog(this).setVisible(true));
        sair.addActionListener(e -> sair());

        setSize(1120, 680);
        setLocationRelativeTo(null);
    }

    public void sair() {
        ctx.login().sair();
        dispose();
        login.voltar();
    }

    public JTabbedPane getAbas() {
        return abas;
    }
}
