package br.edu.prj.eventos.services;

import br.edu.prj.eventos.entities.Evento;
import br.edu.prj.eventos.entities.Perfil;
import br.edu.prj.eventos.entities.Usuario;
import br.edu.prj.eventos.repositories.CompartilhamentoRepository;
import br.edu.prj.eventos.repositories.UsuarioRepository;

/**
 * Centraliza as regras de permissão (matriz do item 2.4 do enunciado).
 *
 * Toda operação dos Services passa por aqui antes de agir, então esconder um botão na tela
 * não é a única proteção: chamar o método diretamente também é bloqueado.
 * O perfil e a situação da conta são sempre lidos do BANCO (e não do objeto recebido),
 * de modo que uma conta desativada ou com perfil alterado perde o acesso imediatamente.
 */
public class Autorizacao {

    private final UsuarioRepository usuarios;
    private final CompartilhamentoRepository compartilhamentos;

    public Autorizacao(UsuarioRepository usuarios, CompartilhamentoRepository compartilhamentos) {
        this.usuarios = usuarios;
        this.compartilhamentos = compartilhamentos;
    }

    /** Confirma que a conta existe e está ativa; devolve os dados atuais do banco. */
    public Usuario exigirAutenticado(Usuario solicitante) {
        if (solicitante == null || solicitante.getId() == null) {
            throw new AcessoNegadoException("É necessário estar autenticado.");
        }
        Usuario atual = usuarios.buscarPorId(solicitante.getId())
                .orElseThrow(() -> new AcessoNegadoException("Sessão inválida. Entre novamente."));
        if (!atual.isAtivo()) {
            throw new AcessoNegadoException("Conta desativada.");
        }
        return atual;
    }

    public Usuario exigirPerfil(Usuario solicitante, Perfil perfil) {
        Usuario atual = exigirAutenticado(solicitante);
        if (atual.getPerfil() != perfil) {
            throw new AcessoNegadoException("Operação permitida somente para o perfil " + perfil.getDescricao() + ".");
        }
        return atual;
    }

    /** Somente o autor do evento pode alterar, excluir, compartilhar ou gerenciar as mídias dele. */
    public void exigirAutorDoEvento(Usuario solicitante, Evento evento) {
        Usuario atual = exigirPerfil(solicitante, Perfil.AUTOR);
        if (!atual.getId().equals(evento.getAutorId())) {
            throw new AcessoNegadoException("Você só pode gerenciar eventos de sua autoria.");
        }
    }

    /**
     * Pode consultar o evento: o próprio autor ou um visualizador com quem ele foi compartilhado.
     * O administrador NÃO tem acesso automático ao conteúdo dos eventos.
     * O compartilhamento é consultado no banco a cada acesso, por isso a revogação vale na próxima consulta.
     */
    public void exigirLeituraDoEvento(Usuario solicitante, Evento evento) {
        Usuario atual = exigirAutenticado(solicitante);
        boolean ehAutor = atual.getPerfil() == Perfil.AUTOR && atual.getId().equals(evento.getAutorId());
        boolean ehVisualizadorAutorizado = atual.getPerfil() == Perfil.VISUALIZADOR
                && compartilhamentos.existe(evento.getId(), atual.getId());
        if (!ehAutor && !ehVisualizadorAutorizado) {
            throw new AcessoNegadoException("Você não tem permissão para acessar este evento.");
        }
    }
}
