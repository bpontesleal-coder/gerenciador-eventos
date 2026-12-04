package br.edu.prj.eventos.infra;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Gera e confere hashes de senha usando PBKDF2 com HMAC-SHA256 e salt aleatorio
 * de 16 bytes. O algoritmo já vem no Java, não precisa de biblioteca externa.
 */
public final class PasswordHasher {

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int ITERACOES = 210_000; // recomendacao OWASP para PBKDF2-SHA256
    private static final int TAMANHO_CHAVE_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordHasher() {
    }

    public static String gerarSalt() {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    public static String hash(char[] senha, String saltBase64) {
        try {
            byte[] salt = Base64.getDecoder().decode(saltBase64);
            PBEKeySpec spec = new PBEKeySpec(senha, salt, ITERACOES, TAMANHO_CHAVE_BITS);
            byte[] hash = SecretKeyFactory.getInstance(ALGORITMO).generateSecret(spec).getEncoded();
            spec.clearPassword();
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Algoritmo de hash indisponível", e);
        }
    }

    /** Compara em tempo constante para não vazar informação pelo tempo de resposta. */
    public static boolean confere(char[] senha, String saltBase64, String hashEsperado) {
        if (senha == null || saltBase64 == null || hashEsperado == null) {
            return false;
        }
        byte[] calculado = Base64.getDecoder().decode(hash(senha, saltBase64));
        byte[] esperado = Base64.getDecoder().decode(hashEsperado);
        return MessageDigest.isEqual(calculado, esperado);
    }
}
