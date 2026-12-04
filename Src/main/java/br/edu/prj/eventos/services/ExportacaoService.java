package br.edu.prj.eventos.services;

import br.edu.prj.eventos.dto.PacoteExportacao;
import br.edu.prj.eventos.dto.PacoteExportacao.EventoExportado;
import br.edu.prj.eventos.dto.PacoteExportacao.MidiaExportada;
import br.edu.prj.eventos.dto.ResultadoImportacao;
import br.edu.prj.eventos.entities.Compartilhamento;
import br.edu.prj.eventos.entities.Evento;
import br.edu.prj.eventos.entities.Midia;
import br.edu.prj.eventos.entities.Perfil;
import br.edu.prj.eventos.entities.Usuario;
import br.edu.prj.eventos.repositories.ArquivoExportacaoBinario;
import br.edu.prj.eventos.repositories.ArquivoExportacaoJson;
import br.edu.prj.eventos.repositories.ArquivoInvalidoException;
import br.edu.prj.eventos.repositories.EventoRepository;
import br.edu.prj.eventos.repositories.UsuarioRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Exportação e importação dos eventos do autor autenticado, com mídias e compartilhamentos.
 * Formatos: JSON (texto) e binário próprio (.gev). A importação cria novos ids,
 * religa mídias/compartilhamentos ao novo evento e ignora eventos que já existem.
 */
public class ExportacaoService {

    public enum Formato { JSON, BINARIO }

    private static final Logger LOG = Logger.getLogger(ExportacaoService.class.getName());

    /** Limite do arquivo importado, para não esgotar a memória com um arquivo enorme ou malicioso. */
    public static final long TAMANHO_MAXIMO_ARQUIVO = 300L * 1024 * 1024;

    private final EventoService eventoService;
    private final MidiaService midiaService;
    private final CompartilhamentoService compartilhamentoService;
    private final EventoRepository eventos;
    private final UsuarioRepository usuarios;
    private final Autorizacao autorizacao;
    private final ArquivoExportacaoJson json = new ArquivoExportacaoJson();
    private final ArquivoExportacaoBinario binario = new ArquivoExportacaoBinario();

    public ExportacaoService(EventoService eventoService, MidiaService midiaService,
                             CompartilhamentoService compartilhamentoService, EventoRepository eventos,
                             UsuarioRepository usuarios, Autorizacao autorizacao) {
        this.eventoService = eventoService;
        this.midiaService = midiaService;
        this.compartilhamentoService = compartilhamentoService;
        this.eventos = eventos;
        this.usuarios = usuarios;
        this.autorizacao = autorizacao;
    }

    public int exportar(Usuario solicitante, Path destino, Formato formato) {
        autorizacao.exigirPerfil(solicitante, Perfil.AUTOR);
        PacoteExportacao pacote = montarPacote(solicitante);
        try {
            if (formato == Formato.JSON) {
                json.gravar(pacote, destino);
            } else {
                binario.gravar(pacote, destino);
            }
        } catch (IOException e) {
            LOG.log(Level.WARNING, "Falha ao gravar a exportação", e);
            throw new NegocioException("Não foi possível gravar o arquivo. Verifique se a pasta permite gravação.");
        }
        return pacote.eventos.size();
    }

    public ResultadoImportacao importar(Usuario solicitante, Path origem, Formato formato) {
        autorizacao.exigirPerfil(solicitante, Perfil.AUTOR);
        PacoteExportacao pacote;
        try {
            if (Files.size(origem) > TAMANHO_MAXIMO_ARQUIVO) {
                throw new NegocioException("Arquivo muito grande para importação (limite de "
                        + TAMANHO_MAXIMO_ARQUIVO / (1024 * 1024) + " MB).");
            }
            pacote = formato == Formato.JSON ? json.ler(origem) : binario.ler(origem);
        } catch (ArquivoInvalidoException e) {
            throw new NegocioException(e.getMessage());
        } catch (IOException e) {
            LOG.log(Level.WARNING, "Falha ao ler o arquivo de importação", e);
            throw new NegocioException("Não foi possível ler o arquivo escolhido.");
        }
        if (pacote.eventos == null) {
            throw new NegocioException("Arquivo sem a lista de eventos.");
        }
        ResultadoImportacao r = new ResultadoImportacao();
        for (EventoExportado ex : pacote.eventos) {
            importarEvento(solicitante, ex, r);
        }
        return r;
    }

    /** Converte a data do arquivo (aaaa-mm-dd); retorna null se estiver ausente ou inválida. */
    private static LocalDate lerData(String texto) {
        if (texto == null) {
            return null;
        }
        try {
            return LocalDate.parse(texto);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private void importarEvento(Usuario autor, EventoExportado ex, ResultadoImportacao r) {
        String rotulo = "Evento '" + ex.nome + "' (id original " + ex.idOriginal + ")";
        LocalDate data = lerData(ex.data);
        if (data == null) {
            r.avisos.add(rotulo + ": data inválida, evento ignorado.");
            r.eventosIgnorados++;
            return;
        }
        if (ex.nome != null && ex.local != null
                && eventos.existeDuplicado(autor.getId(), ex.nome.trim(), data, ex.local.trim())) {
            r.eventosIgnorados++;
            return;
        }
        Evento novo;
        try {
            novo = eventoService.criar(autor, new Evento(ex.nome, data, ex.local, ex.descricao));
        } catch (ValidacaoException e) {
            r.avisos.add(rotulo + ": " + e.getMessage());
            r.eventosIgnorados++;
            return;
        }
        r.eventosImportados++;
        if (ex.midias != null) {
            for (MidiaExportada m : ex.midias) {
                try {
                    midiaService.adicionar(autor, novo.getId(), m.nomeArquivo, m.conteudo);
                    r.midiasImportadas++;
                } catch (ValidacaoException | NegocioException e) {
                    r.avisos.add(rotulo + ", mídia '" + m.nomeArquivo + "': " + e.getMessage());
                }
            }
        }
        if (ex.compartilhadoCom != null) {
            for (String login : ex.compartilhadoCom) {
                Optional<Usuario> vis = login == null ? Optional.empty() : usuarios.buscarPorLogin(login);
                if (vis.isEmpty()) {
                    r.avisos.add(rotulo + ": visualizador '" + login + "' não existe nesta base.");
                    continue;
                }
                try {
                    compartilhamentoService.compartilhar(autor, novo.getId(), vis.get().getId());
                    r.compartilhamentosImportados++;
                } catch (NegocioException e) {
                    r.avisos.add(rotulo + ": " + e.getMessage());
                }
            }
        }
    }

    private PacoteExportacao montarPacote(Usuario autor) {
        PacoteExportacao p = new PacoteExportacao();
        p.exportadoPor = autor.getLogin();
        p.dataExportacao = LocalDateTime.now().withNano(0).toString();
        for (Evento e : eventoService.listarMeus(autor, null)) {
            EventoExportado ex = new EventoExportado();
            ex.idOriginal = e.getId();
            ex.nome = e.getNome();
            ex.data = e.getData().toString();
            ex.local = e.getLocal();
            ex.descricao = e.getDescricao();
            for (Midia meta : midiaService.listar(autor, e.getId(), null)) {
                Midia completa = midiaService.obterConteudo(autor, meta.getId());
                MidiaExportada m = new MidiaExportada();
                m.tipo = completa.getTipo().name();
                m.nomeArquivo = completa.getNomeArquivo();
                m.mimeType = completa.getMimeType();
                m.conteudo = completa.getConteudo();
                ex.midias.add(m);
            }
            for (Compartilhamento c : compartilhamentoService.listarAutorizados(autor, e.getId())) {
                ex.compartilhadoCom.add(c.getVisualizadorLogin());
            }
            p.eventos.add(ex);
        }
        return p;
    }
}
