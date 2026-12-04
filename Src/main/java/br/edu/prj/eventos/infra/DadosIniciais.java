package br.edu.prj.eventos.infra;

import br.edu.prj.eventos.entities.Evento;
import br.edu.prj.eventos.entities.Usuario;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * Popula uma base VAZIA com as contas de teste dos três perfis, eventos, compartilhamentos
 * (script db/dados-demonstracao.sql) e as imagens/vídeos de exemplo (pasta sample/).
 * As mídias passam pelo MidiaService, que valida o conteúdo e grava os bytes no banco.
 */
public class DadosIniciais {

    private static final String SCRIPT = "/db/dados-demonstracao.sql";

    /** Mídias de exemplo de cada evento de demonstração (login do autor, nome do evento, arquivos). */
    private static final List<MidiasDoEvento> MIDIAS = List.of(
            new MidiasDoEvento("ana.autora", "Viagem a Porto de Galinhas", List.of("praia.jpg", "video-praia.mp4")),
            new MidiasDoEvento("ana.autora", "Formatura 2026", List.of("festa.png", "video-festa.mp4")),
            new MidiasDoEvento("ana.autora", "Reunião do projeto PRJ", List.of("reuniao.jpg")),
            new MidiasDoEvento("carlos.autor", "Trilha na Serra do Mar", List.of("trilha.jpg")));

    private record MidiasDoEvento(String loginAutor, String nomeEvento, List<String> arquivos) {
    }

    private final AppContext ctx;

    public DadosIniciais(AppContext ctx) {
        this.ctx = ctx;
    }

    /** Cria os dados somente se ainda não houver nenhum usuário. Retorna true se criou. */
    public boolean popularSeVazio() {
        if (ctx.usuarioRepository.contar() > 0) {
            return false;
        }
        ctx.database.executarScript(SCRIPT);
        for (MidiasDoEvento item : MIDIAS) {
            Usuario autor = ctx.usuarioRepository.buscarPorLogin(item.loginAutor()).orElseThrow();
            Map<String, Evento> eventos = new java.util.HashMap<>();
            ctx.eventoRepository.listarPorAutor(autor.getId(), null).forEach(e -> eventos.put(e.getNome(), e));
            Evento evento = eventos.get(item.nomeEvento());
            for (String arquivo : item.arquivos()) {
                ctx.midiaService.adicionar(autor, evento.getId(), arquivo, lerRecurso("/sample/" + arquivo));
            }
        }
        return true;
    }

    private static byte[] lerRecurso(String caminho) {
        try (InputStream in = DadosIniciais.class.getResourceAsStream(caminho)) {
            if (in == null) {
                throw new IllegalStateException("Recurso de demonstração ausente: " + caminho);
            }
            return in.readAllBytes();
        } catch (IOException e) {
            throw new IllegalStateException("Falha ao ler " + caminho, e);
        }
    }
}
