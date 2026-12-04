package br.edu.prj.eventos.controllers;

import br.edu.prj.eventos.entities.Midia;
import br.edu.prj.eventos.entities.TipoMidia;
import br.edu.prj.eventos.infra.Sessao;
import br.edu.prj.eventos.services.MidiaService;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/** Tela "Mídias do evento" e visualizacao de imagens/vídeos. */
public class MidiaController extends BaseController {

    private final MidiaService service;

    public MidiaController(Sessao sessao, MidiaService service) {
        super(sessao);
        this.service = service;
    }

    /** Adiciona varios arquivos; devolve as mensagens de erro dos que falharam. */
    public Resposta<List<String>> adicionar(long eventoId, File[] arquivos) {
        List<String> erros = new ArrayList<>();
        int ok = 0;
        for (File f : arquivos) {
            Resposta<Midia> r = executar(() -> service.adicionarArquivo(usuarioLogado(), eventoId, f.toPath()), null);
            if (r.isSucesso()) {
                ok++;
            } else {
                erros.add(f.getName() + ": " + r.getMensagem());
            }
        }
        return Resposta.ok(erros, ok + " arquivo(s) adicionado(s).");
    }

    public Resposta<List<Midia>> listar(long eventoId, TipoMidia tipo) {
        return executar(() -> service.listar(usuarioLogado(), eventoId, tipo), null);
    }

    public Resposta<Midia> abrir(long midiaId) {
        return executar(() -> service.obterConteudo(usuarioLogado(), midiaId), null);
    }

    /** Extensões aceitas (para o filtro do seletor de arquivos). */
    public static String[] extensoesAceitas() {
        return java.util.stream.Stream.concat(MidiaService.IMAGENS.keySet().stream(),
                MidiaService.VIDEOS.keySet().stream()).sorted().toArray(String[]::new);
    }

    public static String extensao(String nomeArquivo) {
        return MidiaService.extensao(nomeArquivo);
    }

    public Resposta<Void> remover(long midiaId) {
        return executar(() -> service.remover(usuarioLogado(), midiaId), "Mídia removida.");
    }
}
