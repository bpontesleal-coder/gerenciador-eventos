package br.edu.prj.eventos.controllers;

import br.edu.prj.eventos.dto.ResultadoImportacao;
import br.edu.prj.eventos.infra.Sessao;
import br.edu.prj.eventos.services.ExportacaoService;
import br.edu.prj.eventos.services.ExportacaoService.Formato;
import java.io.File;

/** Exportação/importação de eventos (JSON e binário). */
public class BackupController extends BaseController {

    private final ExportacaoService service;

    public BackupController(Sessao sessao, ExportacaoService service) {
        super(sessao);
        this.service = service;
    }

    public static Formato formatoDoArquivo(File arquivo) {
        return arquivo.getName().toLowerCase().endsWith(".json") ? Formato.JSON : Formato.BINARIO;
    }

    public Resposta<Integer> exportar(File destino) {
        Formato f = formatoDoArquivo(destino);
        return executar(() -> service.exportar(usuarioLogado(), destino.toPath(), f), null);
    }

    public Resposta<ResultadoImportacao> importar(File origem) {
        Formato f = formatoDoArquivo(origem);
        return executar(() -> service.importar(usuarioLogado(), origem.toPath(), f), null);
    }
}
