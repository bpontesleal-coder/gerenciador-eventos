package br.edu.prj.eventos.views;

import br.edu.prj.eventos.App;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Tela "Sobre": nome, versão, integrantes, tecnologias e informações do trabalho. */
public class SobreDialog extends JDialog {

    public SobreDialog(Window pai) {
        super(pai, "Sobre", ModalityType.APPLICATION_MODAL);
        String html = "<html><body style='width:380px'>"
                + "<h2 style='color:#4B2E83'>" + App.NOME + "</h2>"
                + "<b>Versão:</b> " + App.VERSAO + "<br><br>"
                + "<b>Integrantes:</b><ul>"
                + "<li>Bruna Pontes Leal</li>"
                + "<li>Christian William Cunha Leite</li></ul>"
                + "<b>Disciplina:</b> PRJ - Projeto de Sistemas<br>"
                + "<b>Trabalho:</b> Gerenciador de Eventos (entrega 11/12/2026)<br><br>"
                + "<b>Tecnologias:</b> Java 17, Swing com tema FlatLaf, ícones Tabler, JavaFX Media "
                + "(player de vídeo), SQLite (sqlite-jdbc), Maven, Gson, JUnit 5, Mockito, JaCoCo, jpackage<br>"
                + "<b>Arquitetura:</b> Entities, Repositories, Services, Controllers e Views<br>"
                + "<b>Segurança:</b> senhas com PBKDF2-SHA256 + salt, SQL parametrizado, "
                + "controle de acesso nos Services<br><br>"
                + "<b>Desenvolvimento assistido por IA:</b> Claude Code (Anthropic) - ver Docs/USO_DE_IA.md<br><br>"
                + "<b>Banco de dados:</b> " + System.getProperty("user.home").replace('\\', '/')
                + "/.gerenciador-eventos/eventos.db"
                + "</body></html>";
        JLabel texto = new JLabel(html);
        texto.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JLabel logo = new JLabel(new ImageIcon(SobreDialog.class.getResource("/icons/app-icon-64.png")));
        logo.setBorder(BorderFactory.createEmptyBorder(16, 16, 0, 0));
        logo.setVerticalAlignment(JLabel.TOP);

        JButton ok = Tema.comNome(Tema.botaoPrimario("OK", Icones.SUCESSO), "botaoOkSobre");
        ok.addActionListener(e -> dispose());
        JPanel sul = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        sul.add(ok);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(Tema.cabecalho("Sobre o sistema", null, Icones.SOBRE), BorderLayout.NORTH);
        raiz.add(logo, BorderLayout.WEST);
        raiz.add(texto, BorderLayout.CENTER);
        raiz.add(sul, BorderLayout.SOUTH);
        setContentPane(raiz);
        pack();
        setResizable(false);
        setLocationRelativeTo(pai);
    }
}
