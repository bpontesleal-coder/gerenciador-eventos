package br.edu.prj.eventos;

import br.edu.prj.eventos.entities.Usuario;
import br.edu.prj.eventos.infra.AppContext;
import br.edu.prj.eventos.infra.DadosIniciais;
import br.edu.prj.eventos.infra.Database;
import br.edu.prj.eventos.repositories.UsuarioRepository;
import java.nio.file.Path;
import java.util.Optional;
import org.mockito.Mockito;

/** Utilitarios dos testes: cada teste usa um banco SQLite próprio, isolado do banco de producao. */
public final class TestSupport {

    private TestSupport() {
    }

    public static AppContext contextoVazio(Path pasta) {
        return new AppContext(new Database(pasta.resolve("teste.db").toString()));
    }

    /** Banco de teste com os mesmos dados de demonstracao da aplicação. */
    public static AppContext contextoComDados(Path pasta) {
        AppContext ctx = contextoVazio(pasta);
        new DadosIniciais(ctx).popularSeVazio();
        return ctx;
    }

    public static Usuario usuario(AppContext ctx, String login) {
        return ctx.usuarioRepository.buscarPorLogin(login).orElseThrow();
    }

    /**
     * Repositório de usuários falso (Mockito) que já conhece os usuários informados.
     * Necessário porque a Autorização relê o usuário no banco a cada operação.
     */
    public static UsuarioRepository usuariosCadastrados(Usuario... usuarios) {
        UsuarioRepository repo = Mockito.mock(UsuarioRepository.class);
        cadastrar(repo, usuarios);
        return repo;
    }

    /** Ensina um mock de UsuarioRepository a encontrar os usuários pelo id. */
    public static void cadastrar(UsuarioRepository repo, Usuario... usuarios) {
        for (Usuario u : usuarios) {
            Mockito.when(repo.buscarPorId(u.getId())).thenReturn(Optional.of(u));
        }
    }
}
