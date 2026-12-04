package br.edu.prj.eventos.controllers;

import br.edu.prj.eventos.entities.Compartilhamento;
import br.edu.prj.eventos.entities.Usuario;
import br.edu.prj.eventos.infra.Sessao;
import br.edu.prj.eventos.services.CompartilhamentoService;
import java.util.List;

/** Tela "Compartilhamento". */
public class CompartilhamentoController extends BaseController {

    private final CompartilhamentoService service;

    public CompartilhamentoController(Sessao sessao, CompartilhamentoService service) {
        super(sessao);
        this.service = service;
    }

    public Resposta<List<Compartilhamento>> listarAutorizados(long eventoId) {
        return executar(() -> service.listarAutorizados(usuarioLogado(), eventoId), null);
    }

    public Resposta<List<Usuario>> listarVisualizadores() {
        return executar(() -> service.listarVisualizadoresDisponiveis(usuarioLogado()), null);
    }

    public Resposta<Compartilhamento> compartilhar(long eventoId, long visualizadorId) {
        return executar(() -> service.compartilhar(usuarioLogado(), eventoId, visualizadorId),
                "Evento compartilhado.");
    }

    public Resposta<Void> revogar(long eventoId, long visualizadorId) {
        return executar(() -> service.revogar(usuarioLogado(), eventoId, visualizadorId),
                "Compartilhamento revogado.");
    }
}
