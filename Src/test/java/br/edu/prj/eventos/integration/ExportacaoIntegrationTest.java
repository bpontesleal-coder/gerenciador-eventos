package br.edu.prj.eventos.integration;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.prj.eventos.TestSupport;
import br.edu.prj.eventos.dto.ResultadoImportacao;
import br.edu.prj.eventos.entities.Evento;
import br.edu.prj.eventos.entities.Midia;
import br.edu.prj.eventos.entities.Usuario;
import br.edu.prj.eventos.infra.AppContext;
import br.edu.prj.eventos.services.AcessoNegadoException;
import br.edu.prj.eventos.services.ExportacaoService.Formato;
import br.edu.prj.eventos.services.NegocioException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Exporta de uma base e restaura em OUTRA base (novos ids, mesmas mídias e compartilhamentos). */
class ExportacaoIntegrationTest {

    @TempDir
    Path pasta;

    @ParameterizedTest
    @EnumSource(Formato.class)
    void exportarEImportarEmOutraBase(Formato formato) throws Exception {
        AppContext origem = TestSupport.contextoComDados(pasta.resolve("origem"));
        Usuario ana = TestSupport.usuario(origem, "ana.autora");
        Path arquivo = pasta.resolve(formato == Formato.JSON ? "export.json" : "export.gev");
        assertEquals(3, origem.exportacaoService.exportar(ana, arquivo, formato));
        assertTrue(Files.size(arquivo) > 1000);

        // base de destino com os mesmos usuários, sem os eventos da Ana
        AppContext destino = TestSupport.contextoComDados(pasta.resolve("destino"));
        Usuario anaDestino = TestSupport.usuario(destino, "ana.autora");
        for (Evento e : destino.eventoService.listarMeus(anaDestino, null)) {
            destino.eventoService.excluir(anaDestino, e.getId());
        }
        ResultadoImportacao r = destino.exportacaoService.importar(anaDestino, arquivo, formato);
        assertEquals(3, r.eventosImportados);
        assertEquals(5, r.midiasImportadas);
        assertEquals(3, r.compartilhamentosImportados);

        Evento formatura = destino.eventoService.listarMeus(anaDestino, null).stream()
                .filter(e -> e.getNome().equals("Formatura 2026")).findFirst().orElseThrow();
        List<Midia> midias = destino.midiaService.listar(anaDestino, formatura.getId(), null);
        assertEquals(2, midias.size());
        byte[] original = getClass().getResourceAsStream("/sample/festa.png").readAllBytes();
        Midia img = midias.stream().filter(m -> m.getNomeArquivo().equals("festa.png")).findFirst().orElseThrow();
        assertArrayEquals(original, destino.midiaService.obterConteudo(anaDestino, img.getId()).getConteudo());
        assertEquals(2, destino.compartilhamentoService.listarAutorizados(anaDestino, formatura.getId()).size());

        // importar de novo não duplica
        ResultadoImportacao r2 = destino.exportacaoService.importar(anaDestino, arquivo, formato);
        assertEquals(0, r2.eventosImportados);
        assertEquals(3, r2.eventosIgnorados);
    }

    @Test
    void arquivoCorrompidoGeraMensagemClara() throws Exception {
        AppContext ctx = TestSupport.contextoComDados(pasta);
        Usuario ana = TestSupport.usuario(ctx, "ana.autora");
        Path json = pasta.resolve("ruim.json");
        Files.writeString(json, "{ isto não é json");
        assertThrows(NegocioException.class, () -> ctx.exportacaoService.importar(ana, json, Formato.JSON));
        Path bin = pasta.resolve("ruim.gev");
        Files.write(bin, new byte[]{'G', 'E', 'V', 'B', 0, 0, 0, 1, 0});
        assertThrows(NegocioException.class, () -> ctx.exportacaoService.importar(ana, bin, Formato.BINARIO));
        Path outro = pasta.resolve("outro.gev");
        Files.writeString(outro, "PK zip qualquer");
        assertThrows(NegocioException.class, () -> ctx.exportacaoService.importar(ana, outro, Formato.BINARIO));
    }

    @Test
    void visualizadorNaoExportaNemImporta() {
        AppContext ctx = TestSupport.contextoComDados(pasta);
        Usuario bia = TestSupport.usuario(ctx, "bia.visual");
        assertThrows(AcessoNegadoException.class,
                () -> ctx.exportacaoService.exportar(bia, pasta.resolve("x.json"), Formato.JSON));
    }

    @Test
    void importacaoComDadosInvalidosRegistraAvisos() throws Exception {
        AppContext ctx = TestSupport.contextoComDados(pasta);
        Usuario carlos = TestSupport.usuario(ctx, "carlos.autor");
        Path json = pasta.resolve("parcial.json");
        Files.writeString(json, """
                {"versao":1,"eventos":[
                  {"idOriginal":7,"nome":"Valido","data":"2026-04-10","local":"Rua A",
                   "midias":[{"tipo":"IMAGEM","nomeArquivo":"falsa.png","conteudo":"aGVsbG8="}],
                   "compartilhadoCom":["bia.visual","fantasma"]},
                  {"idOriginal":8,"nome":"Data ruim","data":"2026-02-30","local":"Rua B"},
                  {"idOriginal":9,"nome":"","data":"2026-01-01","local":"Rua C"}
                ]}""");
        ResultadoImportacao r = ctx.exportacaoService.importar(carlos, json, Formato.JSON);
        assertEquals(1, r.eventosImportados);
        assertEquals(2, r.eventosIgnorados);
        assertEquals(0, r.midiasImportadas);
        assertEquals(1, r.compartilhamentosImportados);
        assertTrue(r.avisos.size() >= 4, r.resumo());
    }
}
