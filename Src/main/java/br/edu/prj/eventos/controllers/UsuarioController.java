package br.edu.prj.eventos.controllers;

import br.edu.prj.eventos.entities.Perfil;
import br.edu.prj.eventos.entities.Usuario;
import br.edu.prj.eventos.infra.Sessao;
import br.edu.prj.eventos.services.UsuarioService;
import java.util.List;

/** Telas "Usuários" e "Cadastro de usuário" (administrador). */
public class UsuarioController extends BaseController {

    private final UsuarioService service;

    public UsuarioController(Sessao sessao, UsuarioService service) {
        super(sessao);
        this.service = service;
    }

    public Resposta<List<Usuario>> listar(String nome, String login, Perfil perfil) {
        return executar(() -> service.listar(usuarioLogado(), nome, login, perfil), null);
    }

    public Resposta<Usuario> salvar(Long id, String nome, String login, char[] senha, Perfil perfil, boolean ativo) {
        if (id == null) {
            return executar(() -> service.criar(usuarioLogado(), nome, login, senha, perfil),
                    "Usuário cadastrado com sucesso.");
        }
        return executar(() -> service.atualizar(usuarioLogado(), id, nome, login, perfil, ativo),
                "Usuário atualizado com sucesso.");
    }

    public Resposta<Void> excluir(long id) {
        return executar(() -> service.excluir(usuarioLogado(), id), "Usuário excluído.");
    }

    public Resposta<Void> alterarSituacao(long id, boolean ativo) {
        return executar(() -> service.alterarSituacao(usuarioLogado(), id, ativo),
                ativo ? "Conta ativada." : "Conta desativada.");
    }

    public Resposta<Void> redefinirSenha(long id, char[] novaSenha) {
        return executar(() -> service.redefinirSenha(usuarioLogado(), id, novaSenha), "Senha redefinida.");
    }
}
