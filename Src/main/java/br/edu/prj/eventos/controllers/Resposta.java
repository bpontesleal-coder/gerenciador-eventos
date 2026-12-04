package br.edu.prj.eventos.controllers;

/**
 * Resposta padronizada que os controllers devolvem para as telas:
 * indica sucesso/erro, uma mensagem amigavel e, quando houver, os dados.
 */
public class Resposta<T> {

    private final boolean sucesso;
    private final String mensagem;
    private final T dados;

    private Resposta(boolean sucesso, String mensagem, T dados) {
        this.sucesso = sucesso;
        this.mensagem = mensagem;
        this.dados = dados;
    }

    public static <T> Resposta<T> ok(T dados) {
        return new Resposta<>(true, null, dados);
    }

    public static <T> Resposta<T> ok(T dados, String mensagem) {
        return new Resposta<>(true, mensagem, dados);
    }

    public static <T> Resposta<T> erro(String mensagem) {
        return new Resposta<>(false, mensagem, null);
    }

    public boolean isSucesso() { return sucesso; }
    public String getMensagem() { return mensagem; }
    public T getDados() { return dados; }
}
