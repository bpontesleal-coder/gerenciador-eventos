package br.edu.prj.eventos.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.prj.eventos.infra.PasswordHasher;
import java.util.Base64;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PasswordHasherTest {

    @Test
    @DisplayName("Mesma senha com salts diferentes gera hashes diferentes")
    void saltDiferenteGeraHashDiferente() {
        String s1 = PasswordHasher.gerarSalt();
        String s2 = PasswordHasher.gerarSalt();
        assertNotEquals(s1, s2);
        assertNotEquals(PasswordHasher.hash("Senha123".toCharArray(), s1), PasswordHasher.hash("Senha123".toCharArray(), s2));
    }

    @Test
    void confereSenhaCorretaERejeitaErrada() {
        String salt = PasswordHasher.gerarSalt();
        String hash = PasswordHasher.hash("Senha123".toCharArray(), salt);
        assertTrue(PasswordHasher.confere("Senha123".toCharArray(), salt, hash));
        assertFalse(PasswordHasher.confere("senha123".toCharArray(), salt, hash));
        assertFalse(PasswordHasher.confere(null, salt, hash));
    }

    @Test
    void hashNaoContemASenhaETem256Bits() {
        String salt = PasswordHasher.gerarSalt();
        String hash = PasswordHasher.hash("Senha123".toCharArray(), salt);
        assertFalse(hash.contains("Senha123"));
        assertEquals(32, Base64.getDecoder().decode(hash).length);
        assertEquals(16, Base64.getDecoder().decode(salt).length);
    }
}
