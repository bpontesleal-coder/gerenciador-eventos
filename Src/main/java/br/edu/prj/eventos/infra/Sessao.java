package br.edu.prj.eventos.infra;

import br.edu.prj.eventos.entities.Usuario;

/** Guarda o usuário autenticado enquanto a aplicação esta aberta. */
public class Sessao {

    private Usuario usuario;

    public Usuario getUsuario() {
        return usuario;
    }

    public void iniciar(Usuario usuario) {
        this.usuario = usuario;
    }

    public void encerrar() {
        this.usuario = null;
    }

    public boolean autenticado() {
        return usuario != null;
    }
}
