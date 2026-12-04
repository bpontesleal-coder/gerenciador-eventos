package br.edu.prj.eventos.controllers;

import br.edu.prj.eventos.entities.Usuario;
import br.edu.prj.eventos.infra.Sessao;
import br.edu.prj.eventos.services.AuthService;
import java.util.Arrays;

/** Tela de login e "Minha conta". */
public class LoginController extends BaseController {

    private final AuthService authService;

    public LoginController(Sessao sessao, AuthService authService) {
        super(sessao);
        this.authService = authService;
    }

    public Resposta<Usuario> entrar(String login, char[] senha) {
        Resposta<Usuario> r = executar(() -> authService.autenticar(login, senha), null);
        if (senha != null) {
            Arrays.fill(senha, '\0'); // apaga a senha da memória
        }
        if (r.isSucesso()) {
            sessao.iniciar(r.getDados());
        }
        return r;
    }

    public void sair() {
        sessao.encerrar();
    }

    public Usuario getUsuarioLogado() {
        return usuarioLogado();
    }

    public Resposta<Void> alterarMinhaSenha(char[] atual, char[] nova, char[] confirmacao) {
        return executar(() -> authService.alterarPropriaSenha(usuarioLogado(), atual, nova, confirmacao),
                "Senha alterada com sucesso.");
    }
}
