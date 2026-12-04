package br.edu.prj.eventos.views;

import java.awt.Component;

/**
 * Mensagens e confirmações exibidas ao usuário. As telas recebem uma implementação pelo
 * {@link ContextoTela}: na aplicação é {@link MensagensSwing}; nos testes E2E é uma
 * implementação que registra as mensagens sem abrir janelas modais.
 */
public interface Mensagens {

    void info(Component pai, String mensagem);

    void erro(Component pai, String mensagem);

    /** Operações destrutivas sempre pedem confirmação. */
    boolean confirmar(Component pai, String mensagem);

    /** Pede uma senha (ex.: redefinir senha). Retorna null se o usuário cancelar. */
    char[] pedirSenha(Component pai, String mensagem);
}
