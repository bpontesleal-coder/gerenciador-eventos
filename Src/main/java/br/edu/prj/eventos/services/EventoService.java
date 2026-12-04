package br.edu.prj.eventos.services;

import br.edu.prj.eventos.entities.Evento;
import br.edu.prj.eventos.entities.FiltroEvento;
import br.edu.prj.eventos.entities.Perfil;
import br.edu.prj.eventos.entities.Usuario;
import br.edu.prj.eventos.repositories.EventoRepository;
import java.util.List;

/** Regras de negocio dos eventos. */
public class EventoService {

    private final EventoRepository eventos;
    private final Autorizacao autorizacao;

    public EventoService(EventoRepository eventos, Autorizacao autorizacao) {
        this.eventos = eventos;
        this.autorizacao = autorizacao;
    }

    public Evento criar(Usuario solicitante, Evento dados) {
        autorizacao.exigirPerfil(solicitante, Perfil.AUTOR);
        Evento e = validar(dados);
        e.setAutorId(solicitante.getId()); // o autor vem sempre do usuário autenticado
        Evento salvo = eventos.inserir(e);
        salvo.setAutorNome(solicitante.getNome());
        return salvo;
    }

    public Evento atualizar(Usuario solicitante, long id, Evento dados) {
        Evento existente = buscarExistente(id);
        autorizacao.exigirAutorDoEvento(solicitante, existente);
        Evento validado = validar(dados);
        existente.setNome(validado.getNome());
        existente.setData(validado.getData());
        existente.setLocal(validado.getLocal());
        existente.setDescricao(validado.getDescricao());
        eventos.atualizar(existente);
        return existente;
    }

    public void excluir(Usuario solicitante, long id) {
        Evento existente = buscarExistente(id);
        autorizacao.exigirAutorDoEvento(solicitante, existente);
        eventos.excluir(id);
    }

    /** "Meus eventos": somente os eventos criados pelo autor autenticado. */
    public List<Evento> listarMeus(Usuario solicitante, FiltroEvento filtro) {
        autorizacao.exigirPerfil(solicitante, Perfil.AUTOR);
        return eventos.listarPorAutor(solicitante.getId(), filtro);
    }

    /** "Eventos compartilhados": somente os eventos liberados para o visualizador. */
    public List<Evento> listarCompartilhadosComigo(Usuario solicitante, FiltroEvento filtro) {
        autorizacao.exigirPerfil(solicitante, Perfil.VISUALIZADOR);
        return eventos.listarCompartilhadosCom(solicitante.getId(), filtro);
    }

    /** Detalhes do evento (autor dono ou visualizador autorizado). */
    public Evento buscarParaLeitura(Usuario solicitante, long id) {
        Evento e = buscarExistente(id);
        autorizacao.exigirLeituraDoEvento(solicitante, e);
        return e;
    }

    /** Busca o evento garantindo que o solicitante é o autor (usado por outros services). */
    public Evento buscarComoAutor(Usuario solicitante, long id) {
        Evento e = buscarExistente(id);
        autorizacao.exigirAutorDoEvento(solicitante, e);
        return e;
    }

    private Evento buscarExistente(long id) {
        return eventos.buscarPorId(id).orElseThrow(() -> new NegocioException("Evento não encontrado."));
    }

    private Evento validar(Evento dados) {
        if (dados == null) {
            throw new ValidacaoException("Dados do evento não informados.");
        }
        Evento e = new Evento();
        e.setNome(Validacoes.textoObrigatorio(dados.getNome(), "nome", Validacoes.TEXTO_EVENTO_MAX));
        e.setData(Validacoes.data(dados.getData()));
        e.setLocal(Validacoes.textoObrigatorio(dados.getLocal(), "local", Validacoes.TEXTO_EVENTO_MAX));
        e.setDescricao(Validacoes.textoOpcional(dados.getDescricao(), "descrição", Validacoes.DESCRICAO_MAX));
        return e;
    }
}
