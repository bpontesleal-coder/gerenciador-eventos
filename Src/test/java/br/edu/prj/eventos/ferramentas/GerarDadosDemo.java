package br.edu.prj.eventos.ferramentas;

import br.edu.prj.eventos.entities.Usuario;
import br.edu.prj.eventos.infra.AppContext;
import br.edu.prj.eventos.infra.DadosIniciais;
import br.edu.prj.eventos.infra.Database;
import br.edu.prj.eventos.services.ExportacaoService.Formato;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Ferramenta (não é teste) que gera os exemplos de exportação da pasta Docs/exemplos:
 * arquivos JSON e binário (.gev) com os eventos da autora de demonstração Ana.
 * Uso: Scripts/ferramentas.sh exemplos
 */
public final class GerarDadosDemo {

    private GerarDadosDemo() {
    }

    public static void main(String[] args) throws Exception {
        Path saida = Path.of(args.length > 0 ? args[0] : "Docs/exemplos");
        Files.createDirectories(saida);
        Path banco = Files.createTempDirectory("exemplos").resolve("demo.db");
        AppContext ctx = new AppContext(new Database(banco.toString()));
        new DadosIniciais(ctx).popularSeVazio();
        Usuario ana = ctx.usuarioRepository.buscarPorLogin("ana.autora").orElseThrow();
        ctx.exportacaoService.exportar(ana, saida.resolve("exportacao-ana.json"), Formato.JSON);
        ctx.exportacaoService.exportar(ana, saida.resolve("exportacao-ana.gev"), Formato.BINARIO);
        System.out.println("Exemplos gerados em " + saida.toAbsolutePath());
    }
}
