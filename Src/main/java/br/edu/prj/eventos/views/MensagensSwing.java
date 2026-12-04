package br.edu.prj.eventos.views;

import java.awt.Component;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;

/** Implementação de {@link Mensagens} com as caixas de diálogo padrão do Swing. */
public class MensagensSwing implements Mensagens {

    private static final String TITULO = "Gerenciador de Eventos";

    @Override
    public void info(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, TITULO, JOptionPane.INFORMATION_MESSAGE,
                Icones.SUCESSO.tamanho(32));
    }

    @Override
    public void erro(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE,
                Icones.ALERTA.tamanho(32));
    }

    @Override
    public boolean confirmar(Component pai, String mensagem) {
        Object[] opcoes = {"Sim", "Não"};
        int escolha = JOptionPane.showOptionDialog(pai, mensagem, "Confirmar operação", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE, Icones.PERGUNTA.tamanho(32), opcoes, opcoes[1]);
        return escolha == JOptionPane.YES_OPTION;
    }

    @Override
    public char[] pedirSenha(Component pai, String mensagem) {
        JPasswordField campo = new JPasswordField(18);
        int escolha = JOptionPane.showConfirmDialog(pai, new Object[]{mensagem, campo}, "Senha",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, Icones.SENHA.tamanho(32));
        return escolha == JOptionPane.OK_OPTION ? campo.getPassword() : null;
    }
}
