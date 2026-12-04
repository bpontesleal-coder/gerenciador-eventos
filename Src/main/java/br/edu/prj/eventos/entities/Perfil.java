package br.edu.prj.eventos.entities;

/** Perfis de acesso previstos no enunciado. */
public enum Perfil {
    ADMINISTRADOR("Administrador"),
    AUTOR("Autor"),
    VISUALIZADOR("Visualizador");

    private final String descricao;

    Perfil(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
