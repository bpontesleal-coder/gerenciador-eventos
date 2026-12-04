package br.edu.prj.eventos.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.edu.prj.eventos.TestSupport;
import br.edu.prj.eventos.entities.Evento;
import br.edu.prj.eventos.entities.Perfil;
import br.edu.prj.eventos.entities.Usuario;
import br.edu.prj.eventos.repositories.CompartilhamentoRepository;
import br.edu.prj.eventos.repositories.EventoRepository;
import br.edu.prj.eventos.services.AcessoNegadoException;
import br.edu.prj.eventos.services.Autorizacao;
import br.edu.prj.eventos.services.EventoService;
import br.edu.prj.eventos.services.NegocioException;
import br.edu.prj.eventos.services.ValidacaoException;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EventoServiceTest {

    private EventoRepository repo;
    private CompartilhamentoRepository comp;
    private EventoService service;
    private final Usuario autor = new Usuario(2L, "Ana", "ana", Perfil.AUTOR, true);
    private final Usuario outroAutor = new Usuario(3L, "Carlos", "carlos", Perfil.AUTOR, true);
    private final Usuario visualizador = new Usuario(4L, "Bia", "bia", Perfil.VISUALIZADOR, true);
    private final Usuario admin = new Usuario(1L, "Admin", "admin", Perfil.ADMINISTRADOR, true);

    @BeforeEach
    void preparar() {
        repo = mock(EventoRepository.class);
        comp = mock(CompartilhamentoRepository.class);
        service = new EventoService(repo, new Autorizacao(
                TestSupport.usuariosCadastrados(autor, outroAutor, visualizador, admin), comp));
        when(repo.inserir(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    private Evento eventoDaAna() {
        Evento e = new Evento("Festa", LocalDate.of(2026, 5, 1), "Casa", null);
        e.setId(100L);
        e.setAutorId(2L);
        return e;
    }

    @Test
    void autorDoEventoVemDoUsuarioAutenticado() {
        Evento dados = new Evento("  Festa  ", LocalDate.of(2026, 5, 1), "Casa", "   ");
        dados.setAutorId(999L); // tentativa de forjar o autor
        Evento salvo = service.criar(autor, dados);
        assertEquals(2L, salvo.getAutorId());
        assertEquals("Festa", salvo.getNome());
        assertNull(salvo.getDescricao());
    }

    @Test
    void camposObrigatorios() {
        assertThrows(ValidacaoException.class, () -> service.criar(autor, new Evento("", LocalDate.now(), "x", null)));
        assertThrows(ValidacaoException.class, () -> service.criar(autor, new Evento("x", null, "x", null)));
        assertThrows(ValidacaoException.class, () -> service.criar(autor, new Evento("x", LocalDate.now(), " ", null)));
        assertThrows(ValidacaoException.class, () -> service.criar(autor, null));
    }

    @Test
    void somenteAutorCriaEventos() {
        Evento e = new Evento("Festa", LocalDate.now(), "Casa", null);
        assertThrows(AcessoNegadoException.class, () -> service.criar(admin, e));
        assertThrows(AcessoNegadoException.class, () -> service.criar(visualizador, e));
    }

    @Test
    void autorNaoAlteraNemExcluiEventoDeOutro() {
        when(repo.buscarPorId(100L)).thenReturn(Optional.of(eventoDaAna()));
        Evento novo = new Evento("Hack", LocalDate.now(), "x", null);
        assertThrows(AcessoNegadoException.class, () -> service.atualizar(outroAutor, 100L, novo));
        assertThrows(AcessoNegadoException.class, () -> service.excluir(outroAutor, 100L));
        verify(repo, never()).excluir(anyLong());
        verify(repo, never()).atualizar(any());
    }

    @Test
    void visualizadorSoLeEventoCompartilhado() {
        when(repo.buscarPorId(100L)).thenReturn(Optional.of(eventoDaAna()));
        when(comp.existe(100L, 4L)).thenReturn(false);
        assertThrows(AcessoNegadoException.class, () -> service.buscarParaLeitura(visualizador, 100L));
        when(comp.existe(100L, 4L)).thenReturn(true);
        assertEquals(100L, service.buscarParaLeitura(visualizador, 100L).getId());
    }

    @Test
    void administradorNaoVeConteudoDeEventos() {
        when(repo.buscarPorId(100L)).thenReturn(Optional.of(eventoDaAna()));
        assertThrows(AcessoNegadoException.class, () -> service.buscarParaLeitura(admin, 100L));
    }

    @Test
    void eventoInexistente() {
        when(repo.buscarPorId(anyLong())).thenReturn(Optional.empty());
        assertThrows(NegocioException.class, () -> service.excluir(autor, 5L));
    }
}
