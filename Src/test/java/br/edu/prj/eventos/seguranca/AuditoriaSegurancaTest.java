package br.edu.prj.eventos.seguranca;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.prj.eventos.TestSupport;
import br.edu.prj.eventos.entities.Midia;
import br.edu.prj.eventos.entities.Usuario;
import br.edu.prj.eventos.entities.FiltroEvento;
import br.edu.prj.eventos.infra.AppContext;
import br.edu.prj.eventos.services.AcessoNegadoException;
import br.edu.prj.eventos.services.AuthService;
import br.edu.prj.eventos.services.NegocioException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Verificações AUTOMATIZADAS da auditoria de segurança (Docs/AUDITORIA_SEGURANCA.md).
 * Cada teste corresponde a um item do relatório (código SEG-xx no nome).
 */
class AuditoriaSegurancaTest {

    private static final Set<String> SENHAS_DEMO = Set.of("Admin@123", "Autor@123", "Visual@123");

    @TempDir
    Path pasta;

    @Test
    @DisplayName("SEG-01 Senhas armazenadas apenas como hash PBKDF2 com salt único")
    void senhasNaoFicamEmTextoPuro() throws Exception {
        AppContext ctx = TestSupport.contextoComDados(pasta);
        Set<String> salts = new HashSet<>();
        try (Connection c = ctx.database.getConnection(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM usuarios")) {
            while (rs.next()) {
                for (int i = 1; i <= rs.getMetaData().getColumnCount(); i++) {
                    String valor = rs.getString(i);
                    assertFalse(valor != null && SENHAS_DEMO.stream().anyMatch(valor::contains),
                            "senha em texto puro na coluna " + rs.getMetaData().getColumnName(i));
                }
                assertEquals(44, rs.getString("senha_hash").length(), "hash de 256 bits em Base64");
                assertTrue(salts.add(rs.getString("salt")), "salt repetido");
            }
        }
        // e o arquivo do banco também não contem as senhas
        String bruto = new String(Files.readAllBytes(pasta.resolve("teste.db")), java.nio.charset.StandardCharsets.ISO_8859_1);
        SENHAS_DEMO.forEach(s -> assertFalse(bruto.contains(s), "senha encontrada no arquivo .db"));
    }

    @Test
    @DisplayName("SEG-02 Bloqueio temporário após 5 tentativas de login inválidas")
    void bloqueioPorForcaBruta() {
        AppContext ctx = TestSupport.contextoComDados(pasta);
        Instant[] agora = {Instant.parse("2026-12-04T10:00:00Z")};
        Clock relogio = new Clock() {
            @Override public java.time.ZoneId getZone() { return ZoneOffset.UTC; }
            @Override public Clock withZone(java.time.ZoneId z) { return this; }
            @Override public Instant instant() { return agora[0]; }
        };
        AuthService auth = new AuthService(ctx.usuarioRepository, relogio);
        for (int i = 0; i < AuthService.MAX_TENTATIVAS; i++) {
            assertThrows(AcessoNegadoException.class, () -> auth.autenticar("admin", "errada1".toCharArray()));
        }
        AcessoNegadoException e = assertThrows(AcessoNegadoException.class,
                () -> auth.autenticar("admin", "Admin@123".toCharArray()));
        assertTrue(e.getMessage().contains("Aguarde"));
        agora[0] = agora[0].plusSeconds(61);
        assertEquals("admin", auth.autenticar("admin", "Admin@123".toCharArray()).getLogin());
    }

    @Test
    @DisplayName("SEG-03 Visualizador não autorizado não obtém mídias privadas nem enumerando ids")
    void enumeracaoDeMidias() {
        AppContext ctx = TestSupport.contextoComDados(pasta);
        Usuario davi = TestSupport.usuario(ctx, "davi.visual");
        Usuario admin = TestSupport.usuario(ctx, "admin");
        int liberadas = 0;
        int bloqueadas = 0;
        for (long id = 1; id <= 20; id++) {
            long midiaId = id;
            try {
                Midia m = ctx.midiaService.obterConteudo(davi, midiaId);
                // só pode abrir mídias de eventos compartilhados com ele
                assertTrue(ctx.compartilhamentoRepository.existe(m.getEventoId(), davi.getId()));
                liberadas++;
            } catch (AcessoNegadoException e) {
                bloqueadas++;
            } catch (NegocioException e) {
                // id inexistente
            }
            assertThrows(RuntimeException.class, () -> ctx.midiaService.obterConteudo(admin, midiaId));
        }
        assertEquals(3, liberadas);  // formatura (2) + trilha (1)
        assertEquals(3, bloqueadas); // viagem (2) + reunião (1)
    }

    @Test
    @DisplayName("SEG-04 SQL fixo em constantes e sempre parametrizado (nada concatenado)")
    void sqlSomenteParametrizado() throws IOException {
        Pattern concatenacao = Pattern.compile("\"\\s*\\+\\s*[a-z][A-Za-z0-9_.]*");
        Pattern palavraSql = Pattern.compile("\\b(SELECT|INSERT|UPDATE|DELETE|WHERE|ORDER BY|VALUES)\\b");
        Pattern prepare = Pattern.compile("prepareStatement\\(([^,)]+)");
        List<String> violacoes = new ArrayList<>();
        try (Stream<Path> arquivos = Files.walk(Path.of("Src/main/java"))) {
            for (Path p : arquivos.filter(f -> f.toString().endsWith(".java")).toList()) {
                List<String> linhas = Files.readAllLines(p);
                for (int i = 0; i < linhas.size(); i++) {
                    String l = linhas.get(i);
                    String local = p.getFileName() + ":" + (i + 1);
                    if (palavraSql.matcher(l).find() && concatenacao.matcher(l).find()) {
                        violacoes.add(local + " concatena texto SQL -> " + l.trim());
                    }
                    Matcher m = prepare.matcher(l);
                    while (m.find()) {
                        if (!m.group(1).trim().matches("[A-Z][A-Z0-9_]*")) {
                            violacoes.add(local + " prepareStatement sem constante -> " + l.trim());
                        }
                    }
                    if (l.contains("createStatement()") && !p.endsWith("Database.java")) {
                        violacoes.add(local + " usa Statement fora da criação do banco");
                    }
                }
            }
        }
        assertTrue(violacoes.isEmpty(), "Possível SQL inseguro:\n" + String.join("\n", violacoes));
    }

    @Test
    @DisplayName("SEG-05 Nenhuma senha, token ou chave privada no código-fonte e nos recursos")
    void semSegredosNoRepositorio() throws IOException {
        Pattern segredo = Pattern.compile("(?i)((?<![\\w])(api[_-]?key|secret|token|password|senha)[ \\t]*=[ \\t]*\"[^\"]+\"|BEGIN (RSA |EC )?PRIVATE KEY|aws_access_key)");
        Pattern senhaLiteral = Pattern.compile("\"[^\"]*\"\\.toCharArray\\(\\)");
        List<String> achados = new ArrayList<>();
        try (Stream<Path> arquivos = Files.walk(Path.of("Src/main"))) {
            for (Path p : arquivos.filter(Files::isRegularFile)
                    .filter(f -> f.toString().matches(".*\\.(java|properties|xml|json|txt|md|sql)$")).toList()) {
                String conteudo = Files.readString(p);
                Matcher m = segredo.matcher(conteudo);
                while (m.find()) {
                    achados.add(p + " -> " + m.group());
                }
                Matcher s = senhaLiteral.matcher(conteudo);
                while (s.find()) {
                    achados.add(p + " -> senha literal: " + s.group());
                }
                // as senhas de demonstração ficam somente no README; no código só existe o hash
                SENHAS_DEMO.stream().filter(conteudo::contains).forEach(x -> achados.add(p + " -> senha de demonstração"));
            }
        }
        assertTrue(achados.isEmpty(), String.join("\n", achados));
    }

    @Test
    @DisplayName("SEG-06 Importação rejeita arquivo binário com tamanho declarado abusivo (sem estourar memória)")
    void importacaoComTamanhoAbusivo() throws IOException {
        AppContext ctx = TestSupport.contextoComDados(pasta);
        Usuario ana = TestSupport.usuario(ctx, "ana.autora");
        Path arq = pasta.resolve("abuso.gev");
        try (var out = new java.io.DataOutputStream(Files.newOutputStream(arq))) {
            out.write(new byte[]{'G', 'E', 'V', 'B'});
            out.writeInt(1);
            out.writeUTF("x");
            out.writeUTF("x");
            out.writeInt(Integer.MAX_VALUE); // quantidade de eventos absurda
        }
        NegocioException e = assertThrows(NegocioException.class, () -> ctx.exportacaoService.importar(ana, arq,
                br.edu.prj.eventos.services.ExportacaoService.Formato.BINARIO));
        assertTrue(e.getMessage().contains("corrompido"));
    }

    @Test
    @DisplayName("SEG-07 Conta desativada não autentica e usuário não altera o próprio perfil")
    void contaDesativadaEPerfil() {
        AppContext ctx = TestSupport.contextoComDados(pasta);
        assertThrows(AcessoNegadoException.class,
                () -> ctx.authService.autenticar("eva.inativa", "Visual@123".toCharArray()));
        Usuario ana = TestSupport.usuario(ctx, "ana.autora");
        // não existe operação de "alterar meu perfil"; o serviço de usuários recusa não-administradores
        assertThrows(AcessoNegadoException.class, () -> ctx.usuarioService.atualizar(ana, ana.getId(), "Ana",
                "ana.autora", br.edu.prj.eventos.entities.Perfil.ADMINISTRADOR, true));
    }

    @Test
    @DisplayName("SEG-08 Conta desativada durante a sessão perde o acesso imediatamente")
    void contaDesativadaDuranteASessao() {
        AppContext ctx = TestSupport.contextoComDados(pasta);
        Usuario admin = TestSupport.usuario(ctx, "admin");
        Usuario anaNaSessao = ctx.authService.autenticar("ana.autora", "Autor@123".toCharArray());
        assertFalse(ctx.eventoService.listarMeus(anaNaSessao, new FiltroEvento()).isEmpty());

        ctx.usuarioService.alterarSituacao(admin, anaNaSessao.getId(), false);

        // a cópia da sessão ainda diz "ativo", mas a Autorização relê o usuário no banco
        assertTrue(anaNaSessao.isAtivo());
        assertThrows(AcessoNegadoException.class, () -> ctx.eventoService.listarMeus(anaNaSessao, new FiltroEvento()));
    }

    @Test
    @DisplayName("SEG-09 Hash e salt das senhas nunca saem da camada de serviço")
    void credenciaisNaoSaemDosServicos() {
        AppContext ctx = TestSupport.contextoComDados(pasta);
        Usuario admin = ctx.authService.autenticar("admin", "Admin@123".toCharArray());
        assertNull(admin.getSenhaHash());
        assertNull(admin.getSalt());
        for (Usuario u : ctx.usuarioService.listar(admin, null, null, null)) {
            assertNull(u.getSenhaHash(), "hash exposto: " + u.getLogin());
            assertNull(u.getSalt(), "salt exposto: " + u.getLogin());
        }
    }
}
