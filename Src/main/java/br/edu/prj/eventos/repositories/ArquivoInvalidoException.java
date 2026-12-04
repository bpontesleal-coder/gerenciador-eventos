package br.edu.prj.eventos.repositories;

import java.io.IOException;

/**
 * O arquivo de importação foi lido, mas o conteúdo não é válido. A mensagem foi escrita
 * para o usuário final e pode ser exibida na tela (diferente de outros IOException,
 * cujas mensagens técnicas ficam apenas no log).
 */
public class ArquivoInvalidoException extends IOException {

    public ArquivoInvalidoException(String mensagem) {
        super(mensagem);
    }

    public ArquivoInvalidoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
