package br.edu.prj.eventos.services;

import java.time.LocalDate;

/** Validações de entrada reutilizadas pelos Services. */
public final class Validacoes {

    public static final int SENHA_MIN = 6;
    public static final int SENHA_MAX = 64;
    public static final int NOME_MAX = 100;
    public static final int TEXTO_EVENTO_MAX = 150;
    public static final int DESCRICAO_MAX = 2000;
    public static final LocalDate DATA_MINIMA = LocalDate.of(1900, 1, 1);
    public static final LocalDate DATA_MAXIMA = LocalDate.of(2100, 12, 31);

    private Validacoes() {
    }

    public static String textoObrigatorio(String valor, String campo, int max) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacaoException("O campo " + campo + " é obrigatório.");
        }
        String limpo = valor.trim();
        if (limpo.length() > max) {
            throw new ValidacaoException("O campo " + campo + " deve ter no máximo " + max + " caracteres.");
        }
        return limpo;
    }

    public static String textoOpcional(String valor, String campo, int max) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        String limpo = valor.trim();
        if (limpo.length() > max) {
            throw new ValidacaoException("O campo " + campo + " deve ter no máximo " + max + " caracteres.");
        }
        return limpo;
    }

    /** Login: 3 a 30 caracteres, apenas letras, números, ponto, hífen e sublinhado. */
    public static String login(String login) {
        String limpo = textoObrigatorio(login, "login", 30);
        if (!limpo.matches("[A-Za-z0-9._-]{3,30}")) {
            throw new ValidacaoException("O login deve ter de 3 a 30 caracteres (letras, números, ponto, hífen ou sublinhado).");
        }
        return limpo.toLowerCase();
    }

    /** Senha: 6 a 64 caracteres, com pelo menos uma letra e um número. */
    public static void validarSenha(char[] senha) {
        if (senha == null || senha.length < SENHA_MIN || senha.length > SENHA_MAX) {
            throw new ValidacaoException("A senha deve ter entre " + SENHA_MIN + " e " + SENHA_MAX + " caracteres.");
        }
        boolean letra = false;
        boolean numero = false;
        for (char c : senha) {
            if (Character.isLetter(c)) {
                letra = true;
            }
            if (Character.isDigit(c)) {
                numero = true;
            }
        }
        if (!letra || !numero) {
            throw new ValidacaoException("A senha deve conter pelo menos uma letra e um número.");
        }
    }

    public static LocalDate data(LocalDate data) {
        if (data == null) {
            throw new ValidacaoException("O campo data é obrigatório e deve ser uma data válida.");
        }
        if (data.isBefore(DATA_MINIMA) || data.isAfter(DATA_MAXIMA)) {
            throw new ValidacaoException("A data deve estar entre 01/01/1900 e 31/12/2100.");
        }
        return data;
    }
}
