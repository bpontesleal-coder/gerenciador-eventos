package br.edu.prj.eventos.services;

/** Dados inválidos informados pelo usuário (campos obrigatórios, formatos, limites). */
public class ValidacaoException extends RuntimeException {
    public ValidacaoException(String mensagem) {
        super(mensagem);
    }
}
