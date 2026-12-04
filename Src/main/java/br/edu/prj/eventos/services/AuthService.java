package br.edu.prj.eventos.services;

import br.edu.prj.eventos.entities.Usuario;
import br.edu.prj.eventos.infra.PasswordHasher;
import br.edu.prj.eventos.repositories.UsuarioRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/** Autenticação e troca da própria senha. */
public class AuthService {

    private static final String MSG_LOGIN_INVALIDO = "Login ou senha inválidos.";

    /** Proteção contra tentativa e erro: após 5 falhas seguidas, o login fica bloqueado por 1 minuto. */
    public static final int MAX_TENTATIVAS = 5;
    public static final Duration BLOQUEIO = Duration.ofMinutes(1);

    private final UsuarioRepository usuarios;
    private final Clock relogio;
    private final Map<String, Integer> falhas = new HashMap<>();
    private final Map<String, Instant> bloqueadoAte = new HashMap<>();

    public AuthService(UsuarioRepository usuarios) {
        this(usuarios, Clock.systemUTC());
    }

    /** Construtor usado nos testes para controlar o "relogio". */
    public AuthService(UsuarioRepository usuarios, Clock relogio) {
        this.usuarios = usuarios;
        this.relogio = relogio;
    }

    public Usuario autenticar(String login, char[] senha) {
        if (login == null || login.isBlank() || senha == null || senha.length == 0) {
            throw new ValidacaoException("Informe login e senha.");
        }
        String chave = login.trim().toLowerCase(Locale.ROOT);
        Instant fim = bloqueadoAte.get(chave);
        if (fim != null && relogio.instant().isBefore(fim)) {
            throw new AcessoNegadoException("Muitas tentativas inválidas. Aguarde 1 minuto e tente novamente.");
        }
        Optional<Usuario> encontrado = usuarios.buscarPorLogin(login.trim());
        // Mesma mensagem para login inexistente e senha errada (não revela quais logins existem)
        if (encontrado.isEmpty() || !PasswordHasher.confere(senha, encontrado.get().getSalt(),
                encontrado.get().getSenhaHash())) {
            registrarFalha(chave);
            throw new AcessoNegadoException(MSG_LOGIN_INVALIDO);
        }
        falhas.remove(chave);
        bloqueadoAte.remove(chave);
        Usuario u = encontrado.get();
        if (!u.isAtivo()) {
            throw new AcessoNegadoException("Conta desativada. Procure o administrador.");
        }
        return u.semCredenciais(); // a sessão não precisa guardar hash e salt
    }

    private void registrarFalha(String chave) {
        int n = falhas.merge(chave, 1, Integer::sum);
        if (n >= MAX_TENTATIVAS) {
            bloqueadoAte.put(chave, relogio.instant().plus(BLOQUEIO));
            falhas.remove(chave);
        }
    }

    /** Qualquer usuário pode trocar a própria senha (mas não o próprio perfil). */
    public void alterarPropriaSenha(Usuario solicitante, char[] senhaAtual, char[] novaSenha, char[] confirmacao) {
        if (solicitante == null || solicitante.getId() == null) {
            throw new AcessoNegadoException("É necessário estar autenticado.");
        }
        Usuario atual = usuarios.buscarPorId(solicitante.getId())
                .orElseThrow(() -> new AcessoNegadoException("Sessão inválida. Entre novamente."));
        if (!atual.isAtivo()) {
            throw new AcessoNegadoException("Conta desativada.");
        }
        if (!PasswordHasher.confere(senhaAtual, atual.getSalt(), atual.getSenhaHash())) {
            throw new ValidacaoException("Senha atual incorreta.");
        }
        if (!java.util.Arrays.equals(novaSenha, confirmacao)) {
            throw new ValidacaoException("A confirmação não confere com a nova senha.");
        }
        Validacoes.validarSenha(novaSenha);
        String salt = PasswordHasher.gerarSalt();
        usuarios.atualizarSenha(atual.getId(), PasswordHasher.hash(novaSenha, salt), salt);
    }
}
