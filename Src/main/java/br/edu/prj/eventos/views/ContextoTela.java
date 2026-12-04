package br.edu.prj.eventos.views;

import br.edu.prj.eventos.controllers.BackupController;
import br.edu.prj.eventos.controllers.CompartilhamentoController;
import br.edu.prj.eventos.controllers.EventoController;
import br.edu.prj.eventos.controllers.LoginController;
import br.edu.prj.eventos.controllers.MidiaController;
import br.edu.prj.eventos.controllers.UsuarioController;

/**
 * Tudo o que as telas podem usar: somente os CONTROLLERS e o serviço de mensagens.
 * As telas não recebem services nem repositories, o que mantém a separação das camadas.
 */
public record ContextoTela(
        LoginController login,
        UsuarioController usuarios,
        EventoController eventos,
        MidiaController midias,
        CompartilhamentoController compartilhamentos,
        BackupController backup,
        Mensagens mensagens) {
}
