package br.edu.prj.eventos.infra;

/** Erro de acesso ao banco, sem expor detalhes técnicos para a tela. */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
