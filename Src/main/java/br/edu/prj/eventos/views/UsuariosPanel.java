package br.edu.prj.eventos.views;

import br.edu.prj.eventos.controllers.Resposta;
import br.edu.prj.eventos.entities.Perfil;
import br.edu.prj.eventos.entities.Usuario;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Tela "Usuários": listagem, filtros e operações administrativas. */
public class UsuariosPanel extends JPanel {

    private final ContextoTela ctx;
    private final JTextField filtroNome = Tema.comNome(Tema.campo(new JTextField(12), "Nome", Icones.BUSCAR), "filtroNome");
    private final JTextField filtroLogin = Tema.comNome(Tema.campo(new JTextField(10), "Login", Icones.USUARIO), "filtroLogin");
    private final JComboBox<Object> filtroPerfil = Tema.comNome(new JComboBox<>(), "filtroPerfil");
    private final UsuarioTableModel modelo = new UsuarioTableModel();
    private final JTable tabela = Tema.comNome(new JTable(modelo), "tabelaUsuarios");

    public UsuariosPanel(ContextoTela ctx) {
        super(new BorderLayout(8, 8));
        this.ctx = ctx;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        filtroPerfil.addItem("Todos");
        for (Perfil p : Perfil.values()) {
            filtroPerfil.addItem(p);
        }
        JPanel filtros = Tema.cartao(new FlowLayout(FlowLayout.LEFT, 6, 4));
        filtros.add(Tema.tituloSecao("Filtros", Icones.FILTRO));
        filtros.add(filtroNome);
        filtros.add(filtroLogin);
        filtros.add(new JLabel("Perfil"));
        filtros.add(filtroPerfil);
        JButton buscar = Tema.comNome(Tema.botao("Buscar", Icones.BUSCAR), "botaoBuscar");
        JButton limpar = Tema.comNome(Tema.botao("Limpar", Icones.LIMPAR), "botaoLimpar");
        filtros.add(buscar);
        filtros.add(limpar);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton novo = Tema.comNome(Tema.botaoPrimario("Novo usuário", Icones.ADICIONAR), "botaoNovoUsuario");
        JButton editar = Tema.comNome(Tema.botao("Editar", Icones.EDITAR), "botaoEditarUsuario");
        JButton situacao = Tema.comNome(Tema.botao("Ativar/Desativar", Icones.ATIVAR), "botaoSituacao");
        JButton senha = Tema.comNome(Tema.botao("Redefinir senha", Icones.CHAVE), "botaoRedefinirSenha");
        JButton excluir = Tema.comNome(Tema.botao("Excluir", Icones.EXCLUIR), "botaoExcluirUsuario");
        botoes.add(novo);
        botoes.add(editar);
        botoes.add(situacao);
        botoes.add(senha);
        botoes.add(excluir);

        Tema.estilizarTabela(tabela);
        tabela.getColumnModel().getColumn(0).setMaxWidth(60);

        add(filtros, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(botoes, BorderLayout.SOUTH);

        buscar.addActionListener(e -> carregar());
        filtroNome.addActionListener(e -> carregar());
        filtroLogin.addActionListener(e -> carregar());
        limpar.addActionListener(e -> {
            filtroNome.setText("");
            filtroLogin.setText("");
            filtroPerfil.setSelectedIndex(0);
            carregar();
        });
        novo.addActionListener(e -> abrirFormulario(null));
        editar.addActionListener(e -> {
            Usuario u = selecionado();
            if (u != null) {
                abrirFormulario(u);
            }
        });
        situacao.addActionListener(e -> alternarSituacao());
        senha.addActionListener(e -> redefinirSenha());
        excluir.addActionListener(e -> excluir());
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && selecionado() != null) {
                    abrirFormulario(selecionado());
                }
            }
        });
        carregar();
    }

    public void carregar() {
        Object p = filtroPerfil.getSelectedItem();
        Resposta<List<Usuario>> r = ctx.usuarios().listar(filtroNome.getText(), filtroLogin.getText(),
                p instanceof Perfil perfil ? perfil : null);
        if (r.isSucesso()) {
            modelo.setDados(r.getDados());
        } else {
            ctx.mensagens().erro(this, r.getMensagem());
        }
    }

    private Usuario selecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            ctx.mensagens().erro(this, "Selecione um usuário na tabela.");
            return null;
        }
        return modelo.get(tabela.convertRowIndexToModel(linha));
    }

    private void abrirFormulario(Usuario u) {
        UsuarioFormDialog d = new UsuarioFormDialog(SwingUtilities.getWindowAncestor(this), ctx, u);
        d.setVisible(true);
        if (d.isSalvo()) {
            carregar();
        }
    }

    private void alternarSituacao() {
        Usuario u = selecionado();
        if (u == null) {
            return;
        }
        String acao = u.isAtivo() ? "desativar" : "ativar";
        if (!ctx.mensagens().confirmar(this, "Deseja " + acao + " a conta de " + u.getNome() + "?")) {
            return;
        }
        mostrar(ctx.usuarios().alterarSituacao(u.getId(), !u.isAtivo()));
    }

    private void redefinirSenha() {
        Usuario u = selecionado();
        if (u == null) {
            return;
        }
        char[] nova = ctx.mensagens().pedirSenha(this, "Nova senha para " + u.getLogin()
                + " (mín. 6 caracteres, com letra e número):");
        if (nova != null) {
            mostrar(ctx.usuarios().redefinirSenha(u.getId(), nova));
        }
    }

    private void excluir() {
        Usuario u = selecionado();
        if (u == null) {
            return;
        }
        if (ctx.mensagens().confirmar(this, "Excluir definitivamente o usuário " + u.getNome() + "?")) {
            mostrar(ctx.usuarios().excluir(u.getId()));
        }
    }

    private void mostrar(Resposta<?> r) {
        if (r.isSucesso()) {
            ctx.mensagens().info(this, r.getMensagem());
            carregar();
        } else {
            ctx.mensagens().erro(this, r.getMensagem());
        }
    }

    public JTable getTabela() {
        return tabela;
    }
}
