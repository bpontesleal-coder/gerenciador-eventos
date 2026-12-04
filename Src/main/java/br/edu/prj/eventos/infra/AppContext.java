package br.edu.prj.eventos.infra;

import br.edu.prj.eventos.controllers.BackupController;
import br.edu.prj.eventos.controllers.CompartilhamentoController;
import br.edu.prj.eventos.controllers.EventoController;
import br.edu.prj.eventos.controllers.LoginController;
import br.edu.prj.eventos.controllers.MidiaController;
import br.edu.prj.eventos.controllers.UsuarioController;
import br.edu.prj.eventos.repositories.CompartilhamentoRepository;
import br.edu.prj.eventos.repositories.EventoRepository;
import br.edu.prj.eventos.repositories.MidiaRepository;
import br.edu.prj.eventos.repositories.UsuarioRepository;
import br.edu.prj.eventos.services.AuthService;
import br.edu.prj.eventos.services.Autorizacao;
import br.edu.prj.eventos.services.CompartilhamentoService;
import br.edu.prj.eventos.services.EventoService;
import br.edu.prj.eventos.services.ExportacaoService;
import br.edu.prj.eventos.services.MidiaService;
import br.edu.prj.eventos.services.UsuarioService;

/**
 * "Monta" a aplicação: cria repositories -> services -> controllers e liga uns aos outros
 * (injecao de dependencia manual, sem framework). As telas so conhecem os controllers.
 */
public class AppContext {

    public final Database database;
    public final Sessao sessao = new Sessao();

    public final UsuarioRepository usuarioRepository;
    public final EventoRepository eventoRepository;
    public final MidiaRepository midiaRepository;
    public final CompartilhamentoRepository compartilhamentoRepository;

    public final Autorizacao autorizacao;
    public final AuthService authService;
    public final UsuarioService usuarioService;
    public final EventoService eventoService;
    public final MidiaService midiaService;
    public final CompartilhamentoService compartilhamentoService;
    public final ExportacaoService exportacaoService;

    public final LoginController loginController;
    public final UsuarioController usuarioController;
    public final EventoController eventoController;
    public final MidiaController midiaController;
    public final CompartilhamentoController compartilhamentoController;
    public final BackupController backupController;

    public AppContext(Database database) {
        this.database = database;
        usuarioRepository = new UsuarioRepository(database);
        eventoRepository = new EventoRepository(database);
        midiaRepository = new MidiaRepository(database);
        compartilhamentoRepository = new CompartilhamentoRepository(database);

        autorizacao = new Autorizacao(usuarioRepository, compartilhamentoRepository);
        authService = new AuthService(usuarioRepository);
        usuarioService = new UsuarioService(usuarioRepository, autorizacao);
        eventoService = new EventoService(eventoRepository, autorizacao);
        midiaService = new MidiaService(midiaRepository, eventoRepository, autorizacao);
        compartilhamentoService = new CompartilhamentoService(compartilhamentoRepository, eventoRepository,
                usuarioRepository, autorizacao);
        exportacaoService = new ExportacaoService(eventoService, midiaService, compartilhamentoService,
                eventoRepository, usuarioRepository, autorizacao);

        loginController = new LoginController(sessao, authService);
        usuarioController = new UsuarioController(sessao, usuarioService);
        eventoController = new EventoController(sessao, eventoService);
        midiaController = new MidiaController(sessao, midiaService);
        compartilhamentoController = new CompartilhamentoController(sessao, compartilhamentoService);
        backupController = new BackupController(sessao, exportacaoService);
    }
}
