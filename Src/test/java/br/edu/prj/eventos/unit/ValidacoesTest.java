package br.edu.prj.eventos.unit;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.edu.prj.eventos.services.ValidacaoException;
import br.edu.prj.eventos.services.Validacoes;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ValidacoesTest {

    @Test
    void textoObrigatorioRemoveEspacosERejeitaVazio() {
        assertEquals("Festa", Validacoes.textoObrigatorio("  Festa ", "nome", 10));
        assertThrows(ValidacaoException.class, () -> Validacoes.textoObrigatorio("   ", "nome", 10));
        assertThrows(ValidacaoException.class, () -> Validacoes.textoObrigatorio(null, "nome", 10));
        assertThrows(ValidacaoException.class, () -> Validacoes.textoObrigatorio("12345678901", "nome", 10));
    }

    @Test
    void textoOpcionalAceitaVazio() {
        assertNull(Validacoes.textoOpcional("  ", "descricao", 5));
        assertThrows(ValidacaoException.class, () -> Validacoes.textoOpcional("123456", "descricao", 5));
    }

    @Test
    void loginENormalizadoParaMinusculas() {
        assertEquals("ana.souza", Validacoes.login("Ana.Souza"));
        assertThrows(ValidacaoException.class, () -> Validacoes.login("ab"));
        assertThrows(ValidacaoException.class, () -> Validacoes.login("ana souza"));
        assertThrows(ValidacaoException.class, () -> Validacoes.login("ana';--"));
    }

    @Test
    void senhaExigeLetraENumero() {
        assertDoesNotThrow(() -> Validacoes.validarSenha("abc123".toCharArray()));
        assertThrows(ValidacaoException.class, () -> Validacoes.validarSenha("abcdef".toCharArray()));
        assertThrows(ValidacaoException.class, () -> Validacoes.validarSenha("123456".toCharArray()));
        assertThrows(ValidacaoException.class, () -> Validacoes.validarSenha(null));
    }

    @Test
    void dataDentroDoIntervalo() {
        assertDoesNotThrow(() -> Validacoes.data(LocalDate.of(2026, 2, 28)));
        assertThrows(ValidacaoException.class, () -> Validacoes.data(null));
        assertThrows(ValidacaoException.class, () -> Validacoes.data(LocalDate.of(1899, 12, 31)));
        assertThrows(ValidacaoException.class, () -> Validacoes.data(LocalDate.of(2101, 1, 1)));
    }
}
