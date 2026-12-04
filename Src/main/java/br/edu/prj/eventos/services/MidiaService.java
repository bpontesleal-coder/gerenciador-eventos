package br.edu.prj.eventos.services;

import br.edu.prj.eventos.entities.Evento;
import br.edu.prj.eventos.entities.Midia;
import br.edu.prj.eventos.entities.TipoMidia;
import br.edu.prj.eventos.entities.Usuario;
import br.edu.prj.eventos.repositories.EventoRepository;
import br.edu.prj.eventos.repositories.MidiaRepository;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * Imagens e vídeos dos eventos. Os bytes são validados e gravados no SQLite (BLOB),
 * por isso continuam acessiveis mesmo que o arquivo original seja apagado.
 *
 * Formatos aceitos (documentados no README):
 *  - Imagens: jpg, jpeg, png, gif, bmp - até 10 MB
 *  - Vídeos:  mp4, m4v, mov, avi, mkv, webm - até 50 MB
 */
public class MidiaService {

    public static final long MAX_IMAGEM = 10L * 1024 * 1024;
    public static final long MAX_VIDEO = 50L * 1024 * 1024;

    public static final Map<String, String> IMAGENS = Map.of(
            "jpg", "image/jpeg", "jpeg", "image/jpeg", "png", "image/png",
            "gif", "image/gif", "bmp", "image/bmp");
    public static final Map<String, String> VIDEOS = Map.of(
            "mp4", "video/mp4", "m4v", "video/mp4", "mov", "video/quicktime",
            "avi", "video/x-msvideo", "mkv", "video/x-matroska", "webm", "video/webm");

    private final MidiaRepository midias;
    private final EventoRepository eventos;
    private final Autorizacao autorizacao;

    public MidiaService(MidiaRepository midias, EventoRepository eventos, Autorizacao autorizacao) {
        this.midias = midias;
        this.eventos = eventos;
        this.autorizacao = autorizacao;
    }

    /** Le um arquivo do computador e associa ao evento. */
    public Midia adicionarArquivo(Usuario solicitante, long eventoId, Path arquivo) {
        Evento evento = buscarEvento(eventoId);
        autorizacao.exigirAutorDoEvento(solicitante, evento);
        if (arquivo == null || !Files.isRegularFile(arquivo)) {
            throw new ValidacaoException("Arquivo não encontrado.");
        }
        try {
            long tamanho = Files.size(arquivo);
            // verifica o tamanho ANTES de ler tudo para a memória
            TipoMidia tipo = tipoPelaExtensao(arquivo.getFileName().toString());
            verificarTamanho(tipo, tamanho);
            byte[] bytes = Files.readAllBytes(arquivo);
            return adicionar(solicitante, eventoId, arquivo.getFileName().toString(), bytes);
        } catch (IOException e) {
            throw new ValidacaoException("Não foi possível ler o arquivo: " + arquivo.getFileName());
        }
    }

    /** Associa bytes de uma mídia ao evento (usado também pela importação e dados iniciais). */
    public Midia adicionar(Usuario solicitante, long eventoId, String nomeArquivo, byte[] conteudo) {
        Evento evento = buscarEvento(eventoId);
        autorizacao.exigirAutorDoEvento(solicitante, evento);
        String nome = limparNome(nomeArquivo);
        TipoMidia tipo = tipoPelaExtensao(nome);
        if (conteudo == null || conteudo.length == 0) {
            throw new ValidacaoException("O arquivo está vazio.");
        }
        verificarTamanho(tipo, conteudo.length);
        verificarConteudo(tipo, nome, conteudo);

        Midia m = new Midia();
        m.setEventoId(eventoId);
        m.setTipo(tipo);
        m.setNomeArquivo(nome);
        m.setMimeType(mimeType(nome));
        m.setTamanho(conteudo.length);
        m.setDataInclusao(LocalDateTime.now().withNano(0));
        m.setConteudo(conteudo);
        return midias.inserir(m);
    }

    public List<Midia> listar(Usuario solicitante, long eventoId, TipoMidia tipo) {
        Evento evento = buscarEvento(eventoId);
        autorizacao.exigirLeituraDoEvento(solicitante, evento);
        return midias.listarPorEvento(eventoId, tipo);
    }

    /** Retorna a mídia com os bytes, conferindo o acesso ao evento a que ela pertence. */
    public Midia obterConteudo(Usuario solicitante, long midiaId) {
        Midia m = midias.buscarComConteudo(midiaId)
                .orElseThrow(() -> new NegocioException("Mídia não encontrada."));
        autorizacao.exigirLeituraDoEvento(solicitante, buscarEvento(m.getEventoId()));
        return m;
    }

    public void remover(Usuario solicitante, long midiaId) {
        Midia m = midias.buscarComConteudo(midiaId)
                .orElseThrow(() -> new NegocioException("Mídia não encontrada."));
        autorizacao.exigirAutorDoEvento(solicitante, buscarEvento(m.getEventoId()));
        midias.excluir(midiaId);
    }

    // ---------- validações ----------

    public static String extensao(String nome) {
        int ponto = nome == null ? -1 : nome.lastIndexOf('.');
        return ponto < 0 ? "" : nome.substring(ponto + 1).toLowerCase(Locale.ROOT);
    }

    public static TipoMidia tipoPelaExtensao(String nome) {
        String ext = extensao(nome);
        if (IMAGENS.containsKey(ext)) {
            return TipoMidia.IMAGEM;
        }
        if (VIDEOS.containsKey(ext)) {
            return TipoMidia.VIDEO;
        }
        throw new ValidacaoException("Formato não suportado: '" + ext + "'. Imagens: " + IMAGENS.keySet()
                + " / Vídeos: " + VIDEOS.keySet());
    }

    private static String mimeType(String nome) {
        String ext = extensao(nome);
        return IMAGENS.getOrDefault(ext, VIDEOS.get(ext));
    }

    private static void verificarTamanho(TipoMidia tipo, long tamanho) {
        long max = tipo == TipoMidia.IMAGEM ? MAX_IMAGEM : MAX_VIDEO;
        if (tamanho > max) {
            throw new ValidacaoException("Arquivo muito grande. Limite para " + tipo.name().toLowerCase()
                    + ": " + (max / (1024 * 1024)) + " MB.");
        }
    }

    /** Confere se o conteúdo realmente é do tipo informado (não basta renomear a extensão). */
    private static void verificarConteudo(TipoMidia tipo, String nome, byte[] b) {
        if (tipo == TipoMidia.IMAGEM) {
            try {
                if (ImageIO.read(new ByteArrayInputStream(b)) == null) {
                    throw new ValidacaoException("O arquivo '" + nome + "' não é uma imagem válida.");
                }
            } catch (IOException e) {
                throw new ValidacaoException("O arquivo '" + nome + "' não é uma imagem válida.");
            }
            return;
        }
        String ext = extensao(nome);
        boolean ok;
        switch (ext) {
            case "mp4", "m4v", "mov" -> ok = b.length > 12 && b[4] == 'f' && b[5] == 't' && b[6] == 'y' && b[7] == 'p'
                    || b.length > 8 && (temTexto(b, 4, "moov") || temTexto(b, 4, "mdat") || temTexto(b, 4, "wide"));
            case "avi" -> ok = b.length > 12 && temTexto(b, 0, "RIFF") && temTexto(b, 8, "AVI ");
            case "mkv", "webm" -> ok = b.length > 4 && (b[0] & 0xFF) == 0x1A && (b[1] & 0xFF) == 0x45
                    && (b[2] & 0xFF) == 0xDF && (b[3] & 0xFF) == 0xA3;
            default -> ok = false;
        }
        if (!ok) {
            throw new ValidacaoException("O arquivo '" + nome + "' não é um vídeo " + ext + " válido.");
        }
    }

    private static boolean temTexto(byte[] b, int pos, String texto) {
        if (b.length < pos + texto.length()) {
            return false;
        }
        for (int i = 0; i < texto.length(); i++) {
            if (b[pos + i] != texto.charAt(i)) {
                return false;
            }
        }
        return true;
    }

    /** Guarda só o nome do arquivo (sem pastas), evitando caminhos como "../../x". */
    private static String limparNome(String nomeArquivo) {
        if (nomeArquivo == null || nomeArquivo.isBlank()) {
            throw new ValidacaoException("Nome de arquivo inválido.");
        }
        String nome = nomeArquivo.replace('\\', '/');
        nome = nome.substring(nome.lastIndexOf('/') + 1).trim();
        nome = nome.replaceAll("[\\p{Cntrl}:*?\"<>|]", "_");
        if (nome.isEmpty() || nome.equals(".") || nome.equals("..")) {
            throw new ValidacaoException("Nome de arquivo inválido.");
        }
        return nome.length() > 120 ? nome.substring(nome.length() - 120) : nome;
    }

    private Evento buscarEvento(long id) {
        return eventos.buscarPorId(id).orElseThrow(() -> new NegocioException("Evento não encontrado."));
    }
}
