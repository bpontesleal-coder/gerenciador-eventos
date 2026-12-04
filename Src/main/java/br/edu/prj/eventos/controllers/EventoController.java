package br.edu.prj.eventos.controllers;

import br.edu.prj.eventos.entities.Evento;
import br.edu.prj.eventos.entities.FiltroEvento;
import br.edu.prj.eventos.infra.Sessao;
import br.edu.prj.eventos.services.EventoService;
import java.util.List;

/** Telas "Meus eventos", "Cadastro de evento", "Eventos compartilhados" e "Detalhes". */
public class EventoController extends BaseController {

    private final EventoService service;

    public EventoController(Sessao sessao, EventoService service) {
        super(sessao);
        this.service = service;
    }

    public Resposta<List<Evento>> listarMeus(FiltroEvento filtro) {
        return executar(() -> service.listarMeus(usuarioLogado(), filtro), null);
    }

    public Resposta<List<Evento>> listarCompartilhadosComigo(FiltroEvento filtro) {
        return executar(() -> service.listarCompartilhadosComigo(usuarioLogado(), filtro), null);
    }

    public Resposta<Evento> salvar(Long id, Evento dados) {
        if (id == null) {
            return executar(() -> service.criar(usuarioLogado(), dados), "Evento cadastrado com sucesso.");
        }
        return executar(() -> service.atualizar(usuarioLogado(), id, dados), "Evento atualizado com sucesso.");
    }

    public Resposta<Void> excluir(long id) {
        return executar(() -> service.excluir(usuarioLogado(), id), "Evento excluído.");
    }

    public Resposta<Evento> detalhar(long id) {
        return executar(() -> service.buscarParaLeitura(usuarioLogado(), id), null);
    }
}
