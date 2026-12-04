package br.edu.prj.eventos.blackbox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.prj.eventos.TestSupport;
import br.edu.prj.eventos.controllers.Resposta;
import br.edu.prj.eventos.entities.Evento;
import br.edu.prj.eventos.entities.Perfil;
import br.edu.prj.eventos.infra.AppContext;
import br.edu.prj.eventos.views.Formatos;
import java.nio.file.Path;
import java.util.function.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Testes de CAIXA-PRETA: os casos foram derivados apenas do enunciado (requisitos 2.4, 3.1 e 3.2)
 * e usam somente a "porta de entrada" pública (controllers), sem olhar a implementacao.
 * Tecnicas: particao de equivalencia, análise de valor limite e tabela de decisão (permissões).
 * A tabela completa dos casos está em Docs/testes/CASOS_CAIXA_PRETA.md.
 */
class CaixaPretaTest {

    @TempDir
    Path pasta;
    private AppContext ctx;

    @BeforeEach
    void preparar() {
        ctx = TestSupport.contextoComDados(pasta);
    }

    private void entrar(String login, String senha) {
        assertTrue(ctx.loginController.entrar(login, senha.toCharArray()).isSucesso(), "login " + login);
    }

    @DisplayName("CP-EV: cadastro de evento (nome, data, local, descrição)")
    @ParameterizedTest(name = "[{index}] {0}: nome=''{1}'' data=''{2}'' local=''{3}'' -> {5}")
    @CsvFileSource(resources = "/caixa-preta/eventos.csv", numLinesToSkip = 1, delimiter = ';')
    void cadastroDeEvento(String id, String nome, String data, String local, String descricao, boolean esperado) {
        entrar("ana.autora", "Autor@123");
        String descricaoReal = descricao == null ? null : descricao.replace("{2001}", "x".repeat(2001))
                .replace("{2000}", "x".repeat(2000));
        String nomeReal = nome == null ? null : nome.replace("{151}", "n".repeat(151)).replace("{150}", "n".repeat(150));
        Resposta<Evento> r = ctx.eventoController.salvar(null,
                new Evento(nomeReal, Formatos.data(data), local, descricaoReal));
        assertEquals(esperado, r.isSucesso(), id + " -> " + r.getMensagem());
    }

    @DisplayName("CP-SN: politica de senha (valores limite 5/6 e 64/65 caracteres)")
    @ParameterizedTest(name = "[{index}] {0}: senha com {1} -> {2}")
    @CsvSource(delimiter = ';', quoteCharacter = '"', value = {
        "CP-SN-01;abc12;false",
        "CP-SN-02;abc123;true",
        "CP-SN-03;abcdef;false",
        "CP-SN-04;123456;false",
        "CP-SN-05;{64};true",
        "CP-SN-06;{65};false",
    })
    void politicaDeSenha(String id, String senha, boolean esperado) {
        entrar("admin", "Admin@123");
        String real = senha.replace("{64}", "a1".repeat(32)).replace("{65}", "a1".repeat(32) + "b");
        var r = ctx.usuarioController.salvar(null, "Teste", "teste" + id.substring(6), real.toCharArray(),
                Perfil.VISUALIZADOR, true);
        assertEquals(esperado, r.isSucesso(), id + " -> " + r.getMensagem());
    }

    @DisplayName("CP-LG: cadastro de login (único, 3 a 30 caracteres)")
    @ParameterizedTest(name = "[{index}] {0}: login ''{1}'' -> {2}")
    @CsvSource(delimiter = ';', quoteCharacter = '"', value = {
        "CP-LG-01;novo.usuario;true",
        "CP-LG-02;ab;false",
        "CP-LG-03;abc;true",
        "CP-LG-04;aaaaaaaaaaaaaaaaaaaaaaaaaaaaaa;true",
        "CP-LG-05;aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa;false",
        "CP-LG-06;ana.autora;false",
        "CP-LG-07;ANA.AUTORA;false",
        "CP-LG-08;com espaco;false",
        "CP-LG-09;' OR 1=1 --;false",
    })
    void cadastroDeLogin(String id, String login, boolean esperado) {
        entrar("admin", "Admin@123");
        var r = ctx.usuarioController.salvar(null, "Pessoa", login, "Senha123".toCharArray(), Perfil.AUTOR, true);
        assertEquals(esperado, r.isSucesso(), id + " -> " + r.getMensagem());
    }

    @DisplayName("CP-AU: autenticação")
    @ParameterizedTest(name = "[{index}] {0}: {1} / {2} -> {3}")
    @CsvSource(delimiter = ';', quoteCharacter = '"', value = {
        "CP-AU-01;admin;Admin@123;true",
        "CP-AU-02;ADMIN;Admin@123;true",
        "CP-AU-03;admin;admin@123;false",
        "CP-AU-04;inexistente;Admin@123;false",
        "CP-AU-05;eva.inativa;Visual@123;false",
        "CP-AU-06;' OR '1'='1;' OR '1'='1;false",
        "CP-AU-07;admin;' OR '1'='1;false",
    })
    void autenticacao(String id, String login, String senha, boolean esperado) {
        assertEquals(esperado, ctx.loginController.entrar(login, senha.toCharArray()).isSucesso(), id);
    }

    @DisplayName("CP-PM: matriz de permissões (tabela de decisão do item 2.4)")
    @ParameterizedTest(name = "[{index}] {0}: {1} executa {2} -> {3}")
    @CsvSource(delimiter = ';', quoteCharacter = '"', value = {
        "CP-PM-01;admin;GERENCIAR_USUARIOS;true",
        "CP-PM-02;ana.autora;GERENCIAR_USUARIOS;false",
        "CP-PM-03;bia.visual;GERENCIAR_USUARIOS;false",
        "CP-PM-04;admin;CRIAR_EVENTO;false",
        "CP-PM-05;ana.autora;CRIAR_EVENTO;true",
        "CP-PM-06;bia.visual;CRIAR_EVENTO;false",
        "CP-PM-07;ana.autora;EDITAR_PROPRIO;true",
        "CP-PM-08;carlos.autor;EDITAR_TERCEIRO;false",
        "CP-PM-09;carlos.autor;EXCLUIR_TERCEIRO;false",
        "CP-PM-10;admin;EDITAR_TERCEIRO;false",
        "CP-PM-11;ana.autora;COMPARTILHAR_PROPRIO;true",
        "CP-PM-12;carlos.autor;COMPARTILHAR_TERCEIRO;false",
        "CP-PM-13;bia.visual;COMPARTILHAR_TERCEIRO;false",
        "CP-PM-14;ana.autora;CONSULTAR_PROPRIOS;true",
        "CP-PM-15;admin;CONSULTAR_PROPRIOS;false",
        "CP-PM-16;bia.visual;CONSULTAR_RECEBIDOS;true",
        "CP-PM-17;ana.autora;CONSULTAR_RECEBIDOS;false",
        "CP-PM-18;admin;DETALHAR_PRIVADO;false",
        "CP-PM-19;davi.visual;DETALHAR_PRIVADO;false",
        "CP-PM-20;bia.visual;DETALHAR_COMPARTILHADO;true",
        "CP-PM-21;davi.visual;MIDIA_PRIVADA;false",
        "CP-PM-22;bia.visual;EXCLUIR_TERCEIRO;false",
    })
    void matrizDePermissoes(String id, String login, String operacao, boolean esperado) {
        String senha = switch (login) {
            case "admin" -> "Admin@123";
            case "ana.autora", "carlos.autor" -> "Autor@123";
            default -> "Visual@123";
        };
        // ids dos eventos da Ana, obtidos antes de trocar de usuário
        AppContext c = ctx;
        var ana = TestSupport.usuario(c, "ana.autora");
        var eventosAna = c.eventoService.listarMeus(ana, null);
        long viagem = eventosAna.stream().filter(e -> e.getNome().startsWith("Viagem")).findFirst().orElseThrow().getId();
        long privado = eventosAna.stream().filter(e -> e.getNome().startsWith("Reunião")).findFirst().orElseThrow().getId();
        long midiaPrivada = c.midiaService.listar(ana, privado, null).get(0).getId();
        long davi = TestSupport.usuario(c, "davi.visual").getId();

        entrar(login, senha);
        Evento dados = new Evento("Alterado", java.time.LocalDate.of(2026, 1, 1), "Local", null);
        Supplier<Resposta<?>> acao = switch (operacao) {
            case "GERENCIAR_USUARIOS" -> () -> c.usuarioController.listar(null, null, null);
            case "CRIAR_EVENTO" -> () -> c.eventoController.salvar(null, dados);
            case "EDITAR_PROPRIO", "EDITAR_TERCEIRO" -> () -> c.eventoController.salvar(viagem, dados);
            case "EXCLUIR_TERCEIRO" -> () -> c.eventoController.excluir(viagem);
            case "COMPARTILHAR_PROPRIO", "COMPARTILHAR_TERCEIRO" -> () -> c.compartilhamentoController.compartilhar(viagem, davi);
            case "CONSULTAR_PROPRIOS" -> () -> c.eventoController.listarMeus(null);
            case "CONSULTAR_RECEBIDOS" -> () -> c.eventoController.listarCompartilhadosComigo(null);
            case "DETALHAR_PRIVADO" -> () -> c.eventoController.detalhar(privado);
            case "DETALHAR_COMPARTILHADO" -> () -> c.eventoController.detalhar(viagem);
            case "MIDIA_PRIVADA" -> () -> c.midiaController.abrir(midiaPrivada);
            default -> throw new IllegalArgumentException(operacao);
        };
        Resposta<?> r = acao.get();
        assertEquals(esperado, r.isSucesso(), id + " -> " + r.getMensagem());
    }
}
