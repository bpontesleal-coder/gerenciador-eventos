package br.edu.prj.eventos.services;

/** Operação não permitida para o perfil/usuário autenticado. */
public class AcessoNegadoException extends RuntimeException {
    public AcessoNegadoException(String mensagem) {
        super(mensagem);
    }
}
