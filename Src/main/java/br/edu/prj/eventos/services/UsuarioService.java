package br.edu.prj.eventos.services;

import br.edu.prj.eventos.entities.Perfil;
import br.edu.prj.eventos.entities.Usuario;
import br.edu.prj.eventos.infra.PasswordHasher;
import br.edu.prj.eventos.repositories.UsuarioRepository;
import java.util.List;

/** Gerenciamento de contas: exclusivo do Administrador. */
public class UsuarioService {

    private final UsuarioRepository usuarios;
    private final Autorizacao autorizacao;

    public UsuarioService(UsuarioRepository usuarios, Autorizacao autorizacao) {
        this.usuarios = usuarios;
        this.autorizacao = autorizacao;
    }

    public List<Usuario> listar(Usuario solicitante, String nome, String login, Perfil perfil) {
        autorizacao.exigirPerfil(solicitante, Perfil.ADMINISTRADOR);
        List<Usuario> lista = usuarios.listar(nome, login, perfil);
        // o hash/salt não precisa sair da camada de serviço para a tela
        lista.forEach(u -> { u.setSenhaHash(null); u.setSalt(null); });
        return lista;
    }

    public Usuario buscar(Usuario solicitante, long id) {
        autorizacao.exigirPerfil(solicitante, Perfil.ADMINISTRADOR);
        return usuarios.buscarPorId(id).map(Usuario::semCredenciais)
                .orElseThrow(() -> new NegocioException("Usuário não encontrado."));
    }

    public Usuario criar(Usuario solicitante, String nome, String login, char[] senha, Perfil perfil) {
        autorizacao.exigirPerfil(solicitante, Perfil.ADMINISTRADOR);
        Usuario novo = new Usuario();
        novo.setNome(Validacoes.textoObrigatorio(nome, "nome", Validacoes.NOME_MAX));
        novo.setLogin(Validacoes.login(login));
        if (perfil == null) {
            throw new ValidacaoException("Selecione o perfil do usuário.");
        }
        novo.setPerfil(perfil);
        Validacoes.validarSenha(senha);
        if (usuarios.existeLogin(novo.getLogin(), null)) {
            throw new NegocioException("Já existe um usuário com o login '" + novo.getLogin() + "'.");
        }
        String salt = PasswordHasher.gerarSalt();
        novo.setSalt(salt);
        novo.setSenhaHash(PasswordHasher.hash(senha, salt));
        novo.setAtivo(true);
        return usuarios.inserir(novo).semCredenciais();
    }

    public Usuario atualizar(Usuario solicitante, long id, String nome, String login, Perfil perfil, boolean ativo) {
        autorizacao.exigirPerfil(solicitante, Perfil.ADMINISTRADOR);
        Usuario existente = buscar(solicitante, id);
        String novoLogin = Validacoes.login(login);
        if (usuarios.existeLogin(novoLogin, id)) {
            throw new NegocioException("Já existe um usuário com o login '" + novoLogin + "'.");
        }
        if (perfil == null) {
            throw new ValidacaoException("Selecione o perfil do usuário.");
        }
        boolean eraAdminAtivo = existente.getPerfil() == Perfil.ADMINISTRADOR && existente.isAtivo();
        boolean continuaAdminAtivo = perfil == Perfil.ADMINISTRADOR && ativo;
        if (eraAdminAtivo && !continuaAdminAtivo && usuarios.contarAdministradoresAtivos() <= 1) {
            throw new NegocioException("O sistema precisa de pelo menos um administrador ativo.");
        }
        if (existente.getPerfil() == Perfil.AUTOR && perfil != Perfil.AUTOR
                && usuarios.contarEventosDoAutor(id) > 0) {
            throw new NegocioException("Este autor possui eventos; o perfil não pode ser alterado.");
        }
        existente.setNome(Validacoes.textoObrigatorio(nome, "nome", Validacoes.NOME_MAX));
        existente.setLogin(novoLogin);
        existente.setPerfil(perfil);
        existente.setAtivo(ativo);
        usuarios.atualizar(existente);
        return existente;
    }

    /** Ativa ou desativa a conta (usuário desativado não consegue entrar). */
    public void alterarSituacao(Usuario solicitante, long id, boolean ativo) {
        Usuario u = buscar(solicitante, id);
        atualizar(solicitante, id, u.getNome(), u.getLogin(), u.getPerfil(), ativo);
    }

    public void redefinirSenha(Usuario solicitante, long id, char[] novaSenha) {
        autorizacao.exigirPerfil(solicitante, Perfil.ADMINISTRADOR);
        buscar(solicitante, id);
        Validacoes.validarSenha(novaSenha);
        String salt = PasswordHasher.gerarSalt();
        usuarios.atualizarSenha(id, PasswordHasher.hash(novaSenha, salt), salt);
    }

    public void excluir(Usuario solicitante, long id) {
        autorizacao.exigirPerfil(solicitante, Perfil.ADMINISTRADOR);
        Usuario alvo = buscar(solicitante, id);
        if (alvo.getId().equals(solicitante.getId())) {
            throw new NegocioException("Você não pode excluir a sua própria conta.");
        }
        if (alvo.getPerfil() == Perfil.ADMINISTRADOR && alvo.isAtivo() && usuarios.contarAdministradoresAtivos() <= 1) {
            throw new NegocioException("O sistema precisa de pelo menos um administrador ativo.");
        }
        if (usuarios.contarEventosDoAutor(id) > 0) {
            throw new NegocioException("Este autor possui eventos cadastrados. Desative a conta em vez de excluir.");
        }
        usuarios.excluir(id);
    }
}
