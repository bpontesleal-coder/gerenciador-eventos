package br.edu.prj.eventos.services;

import br.edu.prj.eventos.entities.Compartilhamento;
import br.edu.prj.eventos.entities.Evento;
import br.edu.prj.eventos.entities.Perfil;
import br.edu.prj.eventos.entities.Usuario;
import br.edu.prj.eventos.repositories.CompartilhamentoRepository;
import br.edu.prj.eventos.repositories.EventoRepository;
import br.edu.prj.eventos.repositories.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.List;

/** Concessão e revogação de acesso aos eventos. */
public class CompartilhamentoService {

    private final CompartilhamentoRepository compartilhamentos;
    private final EventoRepository eventos;
    private final UsuarioRepository usuarios;
    private final Autorizacao autorizacao;

    public CompartilhamentoService(CompartilhamentoRepository compartilhamentos, EventoRepository eventos,
                                   UsuarioRepository usuarios, Autorizacao autorizacao) {
        this.compartilhamentos = compartilhamentos;
        this.eventos = eventos;
        this.usuarios = usuarios;
        this.autorizacao = autorizacao;
    }

    public Compartilhamento compartilhar(Usuario solicitante, long eventoId, long visualizadorId) {
        Evento evento = buscarEvento(eventoId);
        autorizacao.exigirAutorDoEvento(solicitante, evento);
        Usuario vis = usuarios.buscarPorId(visualizadorId)
                .orElseThrow(() -> new NegocioException("Usuário não encontrado."));
        if (vis.getPerfil() != Perfil.VISUALIZADOR) {
            throw new NegocioException("Eventos só podem ser compartilhados com usuários do perfil Visualizador.");
        }
        if (!vis.isAtivo()) {
            throw new NegocioException("O usuário " + vis.getLogin() + " está desativado.");
        }
        if (compartilhamentos.existe(eventoId, visualizadorId)) {
            throw new NegocioException("O evento já está compartilhado com " + vis.getNome() + ".");
        }
        Compartilhamento c = new Compartilhamento();
        c.setEventoId(eventoId);
        c.setVisualizadorId(visualizadorId);
        c.setVisualizadorNome(vis.getNome());
        c.setVisualizadorLogin(vis.getLogin());
        c.setDataCompartilhamento(LocalDateTime.now().withNano(0));
        return compartilhamentos.inserir(c);
    }

    public void revogar(Usuario solicitante, long eventoId, long visualizadorId) {
        Evento evento = buscarEvento(eventoId);
        autorizacao.exigirAutorDoEvento(solicitante, evento);
        if (!compartilhamentos.existe(eventoId, visualizadorId)) {
            throw new NegocioException("Este compartilhamento não existe.");
        }
        compartilhamentos.excluir(eventoId, visualizadorId);
    }

    /** Pessoas autorizadas a ver o evento (somente o autor consulta). */
    public List<Compartilhamento> listarAutorizados(Usuario solicitante, long eventoId) {
        Evento evento = buscarEvento(eventoId);
        autorizacao.exigirAutorDoEvento(solicitante, evento);
        return compartilhamentos.listarPorEvento(eventoId);
    }

    /** Visualizadores ativos que o autor pode escolher na tela de compartilhamento. */
    public List<Usuario> listarVisualizadoresDisponiveis(Usuario solicitante) {
        autorizacao.exigirPerfil(solicitante, Perfil.AUTOR);
        return usuarios.listar(null, null, Perfil.VISUALIZADOR).stream()
                .filter(Usuario::isAtivo)
                .map(Usuario::semCredenciais)
                .toList();
    }

    private Evento buscarEvento(long id) {
        return eventos.buscarPorId(id).orElseThrow(() -> new NegocioException("Evento não encontrado."));
    }
}
