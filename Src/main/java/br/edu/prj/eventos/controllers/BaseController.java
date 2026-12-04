package br.edu.prj.eventos.controllers;

import br.edu.prj.eventos.entities.Usuario;
import br.edu.prj.eventos.infra.DataAccessException;
import br.edu.prj.eventos.infra.Sessao;
import br.edu.prj.eventos.services.AcessoNegadoException;
import br.edu.prj.eventos.services.NegocioException;
import br.edu.prj.eventos.services.ValidacaoException;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Comportamento comum dos controllers: pegar o usuário da sessão, chamar o service
 * e transformar exceções em mensagens compreensíveis para a tela.
 */
public abstract class BaseController {

    private static final Logger LOG = Logger.getLogger(BaseController.class.getName());

    protected final Sessao sessao;

    protected BaseController(Sessao sessao) {
        this.sessao = sessao;
    }

    protected Usuario usuarioLogado() {
        return sessao.getUsuario();
    }

    protected <T> Resposta<T> executar(Supplier<T> acao, String mensagemSucesso) {
        try {
            return Resposta.ok(acao.get(), mensagemSucesso);
        } catch (ValidacaoException | NegocioException | AcessoNegadoException e) {
            return Resposta.erro(e.getMessage());
        } catch (DataAccessException e) {
            LOG.log(Level.SEVERE, e.getMessage(), e);
            return Resposta.erro("Erro ao acessar o banco de dados. Tente novamente.");
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Erro inesperado", e);
            return Resposta.erro("Ocorreu um erro inesperado. Tente novamente.");
        }
    }

    protected Resposta<Void> executar(Runnable acao, String mensagemSucesso) {
        return executar(() -> {
            acao.run();
            return null;
        }, mensagemSucesso);
    }
}
