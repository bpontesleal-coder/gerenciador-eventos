package br.edu.prj.eventos.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.edu.prj.eventos.TestSupport;
import br.edu.prj.eventos.entities.Perfil;
import br.edu.prj.eventos.entities.Usuario;
import br.edu.prj.eventos.repositories.CompartilhamentoRepository;
import br.edu.prj.eventos.repositories.UsuarioRepository;
import br.edu.prj.eventos.services.AcessoNegadoException;
import br.edu.prj.eventos.services.Autorizacao;
import br.edu.prj.eventos.services.NegocioException;
import br.edu.prj.eventos.services.UsuarioService;
import br.edu.prj.eventos.services.ValidacaoException;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/** Testes unitarios do UsuarioService com o repositorio substituido por mock (Mockito). */
class UsuarioServiceTest {

    private UsuarioRepository repo;
    private UsuarioService service;
    private final Usuario admin = new Usuario(1L, "Admin", "admin", Perfil.ADMINISTRADOR, true);
    private final Usuario autor = new Usuario(2L, "Autor", "autor", Perfil.AUTOR, true);

    @BeforeEach
    void preparar() {
        repo = mock(UsuarioRepository.class);
        TestSupport.cadastrar(repo, admin, autor);
        service = new UsuarioService(repo, new Autorizacao(repo, mock(CompartilhamentoRepository.class)));
        when(repo.inserir(any())).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setId(10L);
            return u;
        });
    }

    @Test
    void criarGuardaHashESaltNuncaASenha() {
        Usuario u = service.criar(admin, "Maria", "Maria.Silva", "Senha123".toCharArray(), Perfil.AUTOR);
        ArgumentCaptor<Usuario> cap = ArgumentCaptor.forClass(Usuario.class);
        verify(repo).inserir(cap.capture());
        assertEquals("maria.silva", cap.getValue().getLogin());
        assertNotNull(cap.getValue().getSalt());
        assertNotEquals("Senha123", cap.getValue().getSenhaHash());
        assertEquals(10L, u.getId());
    }

    @Test
    void loginDuplicadoEhRejeitado() {
        when(repo.existeLogin(eq("maria"), any())).thenReturn(true);
        assertThrows(NegocioException.class,
                () -> service.criar(admin, "Maria", "maria", "Senha123".toCharArray(), Perfil.AUTOR));
        verify(repo, never()).inserir(any());
    }

    @Test
    void somenteAdministradorGerenciaUsuarios() {
        assertThrows(AcessoNegadoException.class,
                () -> service.criar(autor, "Maria", "maria", "Senha123".toCharArray(), Perfil.AUTOR));
        assertThrows(AcessoNegadoException.class, () -> service.listar(autor, null, null, null));
        assertThrows(AcessoNegadoException.class, () -> service.excluir(autor, 5L));
        assertThrows(AcessoNegadoException.class, () -> service.listar(null, null, null, null));
    }

    @Test
    void perfilObrigatorio() {
        assertThrows(ValidacaoException.class,
                () -> service.criar(admin, "Maria", "maria", "Senha123".toCharArray(), null));
    }

    @Test
    void naoExcluiAPropriaConta() {
        when(repo.buscarPorId(1L)).thenReturn(Optional.of(admin));
        assertThrows(NegocioException.class, () -> service.excluir(admin, 1L));
    }

    @Test
    void naoExcluiAutorComEventos() {
        when(repo.buscarPorId(2L)).thenReturn(Optional.of(autor));
        when(repo.contarEventosDoAutor(2L)).thenReturn(3);
        assertThrows(NegocioException.class, () -> service.excluir(admin, 2L));
        verify(repo, never()).excluir(anyLong());
    }

    @Test
    void naoDesativaOUltimoAdministrador() {
        Usuario outroAdmin = new Usuario(3L, "Outro", "outro", Perfil.ADMINISTRADOR, true);
        when(repo.buscarPorId(3L)).thenReturn(Optional.of(outroAdmin));
        when(repo.contarAdministradoresAtivos()).thenReturn(1);
        assertThrows(NegocioException.class, () -> service.alterarSituacao(admin, 3L, false));
    }

    @Test
    void redefinirSenhaValidaNovaSenha() {
        when(repo.buscarPorId(2L)).thenReturn(Optional.of(autor));
        assertThrows(ValidacaoException.class, () -> service.redefinirSenha(admin, 2L, "curta".toCharArray()));
        service.redefinirSenha(admin, 2L, "NovaSenha1".toCharArray());
        verify(repo).atualizarSenha(eq(2L), anyString(), anyString());
    }
}
