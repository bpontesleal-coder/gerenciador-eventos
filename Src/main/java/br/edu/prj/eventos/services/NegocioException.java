package br.edu.prj.eventos.services;

/** Regra de negocio violada (ex.: login duplicado, compartilhamento repetido). */
public class NegocioException extends RuntimeException {
    public NegocioException(String mensagem) {
        super(mensagem);
    }
}
