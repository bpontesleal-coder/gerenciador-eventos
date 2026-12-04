package br.edu.prj.eventos.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.edu.prj.eventos.TestSupport;
import br.edu.prj.eventos.entities.Evento;
import br.edu.prj.eventos.entities.Midia;
import br.edu.prj.eventos.entities.Perfil;
import br.edu.prj.eventos.entities.TipoMidia;
import br.edu.prj.eventos.entities.Usuario;
import br.edu.prj.eventos.repositories.CompartilhamentoRepository;
import br.edu.prj.eventos.repositories.EventoRepository;
import br.edu.prj.eventos.repositories.MidiaRepository;
import br.edu.prj.eventos.services.AcessoNegadoException;
import br.edu.prj.eventos.services.Autorizacao;
import br.edu.prj.eventos.services.MidiaService;
import br.edu.prj.eventos.services.ValidacaoException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MidiaServiceTest {

    private MidiaRepository midias;
    private MidiaService service;
    private final Usuario autor = new Usuario(2L, "Ana", "ana", Perfil.AUTOR, true);
    private final Usuario outro = new Usuario(3L, "Carlos", "carlos", Perfil.AUTOR, true);

    @BeforeEach
    void preparar() {
        midias = mock(MidiaRepository.class);
        EventoRepository eventos = mock(EventoRepository.class);
        Evento e = new Evento("Festa", LocalDate.now(), "Casa", null);
        e.setId(1L);
        e.setAutorId(2L);
        when(eventos.buscarPorId(1L)).thenReturn(Optional.of(e));
        when(midias.inserir(any())).thenAnswer(inv -> inv.getArgument(0));
        service = new MidiaService(midias, eventos, new Autorizacao(TestSupport.usuariosCadastrados(autor, outro),
                mock(CompartilhamentoRepository.class)));
    }

    private static byte[] recurso(String nome) throws Exception {
        try (InputStream in = MidiaServiceTest.class.getResourceAsStream("/sample/" + nome)) {
            return in.readAllBytes();
        }
    }

    @Test
    void aceitaImagemEVideoValidos() throws Exception {
        Midia img = service.adicionar(autor, 1L, "praia.jpg", recurso("praia.jpg"));
        assertEquals(TipoMidia.IMAGEM, img.getTipo());
        assertEquals("image/jpeg", img.getMimeType());
        Midia vid = service.adicionar(autor, 1L, "video-praia.mp4", recurso("video-praia.mp4"));
        assertEquals(TipoMidia.VIDEO, vid.getTipo());
    }

    @Test
    void rejeitaExtensaoNaoSuportada() {
        assertThrows(ValidacaoException.class, () -> service.adicionar(autor, 1L, "virus.exe", new byte[]{1, 2}));
        assertThrows(ValidacaoException.class, () -> service.adicionar(autor, 1L, "semextensao", new byte[]{1}));
    }

    @Test
    void rejeitaArquivoFalsoComExtensaoDeImagemOuVideo() {
        byte[] texto = "isto não é uma imagem".getBytes();
        assertThrows(ValidacaoException.class, () -> service.adicionar(autor, 1L, "falsa.png", texto));
        assertThrows(ValidacaoException.class, () -> service.adicionar(autor, 1L, "falso.mp4", texto));
        assertThrows(ValidacaoException.class, () -> service.adicionar(autor, 1L, "falso.avi", texto));
        assertThrows(ValidacaoException.class, () -> service.adicionar(autor, 1L, "vazio.jpg", new byte[0]));
        verify(midias, never()).inserir(any());
    }

    @Test
    void rejeitaImagemAcimaDoLimite() {
        byte[] grande = new byte[(int) MidiaService.MAX_IMAGEM + 1];
        assertThrows(ValidacaoException.class, () -> service.adicionar(autor, 1L, "grande.png", grande));
    }

    @Test
    void removeCaminhoDoNomeDoArquivo() throws Exception {
        Midia m = service.adicionar(autor, 1L, "..\\..\\pasta/../praia.jpg", recurso("praia.jpg"));
        assertEquals("praia.jpg", m.getNomeArquivo());
    }

    @Test
    void somenteOAutorDoEventoAdicionaMidia() {
        assertThrows(AcessoNegadoException.class, () -> service.adicionar(outro, 1L, "praia.jpg", recurso("praia.jpg")));
    }
}
