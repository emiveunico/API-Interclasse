package com.example.util;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Hash de senha. A senha NUNCA é guardada em texto puro: guardamos "iteracoes:sal:hash".
 * - sal: bytes aleatórios; duas senhas iguais geram hashes diferentes;
 * - PBKDF2: algoritmo lento de propósito, para dificultar ataques de força bruta.
 */
public final class SenhaUtil {

    private static final int ITERACOES = 65_536;
    private static final int BITS_DO_HASH = 256;
    private static final int BYTES_DO_SAL = 16;
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private SenhaUtil() {
    }

    public static String gerarHash(String senha) {
        byte[] sal = new byte[BYTES_DO_SAL];
        ALEATORIO.nextBytes(sal);
        byte[] hash = calcular(senha.toCharArray(), sal, ITERACOES);
        return ITERACOES + ":" + Base64.getEncoder().encodeToString(sal)
                + ":" + Base64.getEncoder().encodeToString(hash);
    }

    /** Confere a senha digitada contra o texto guardado no banco. */
    public static boolean conferir(String senha, String armazenado) {
        if (senha == null || armazenado == null) {
            return false;
        }
        String[] partes = armazenado.split(":");
        if (partes.length != 3) {
            return false;
        }
        try {
            int iteracoes = Integer.parseInt(partes[0]);
            byte[] sal = Base64.getDecoder().decode(partes[1]);
            byte[] esperado = Base64.getDecoder().decode(partes[2]);
            byte[] calculado = calcular(senha.toCharArray(), sal, iteracoes);
            return MessageDigest.isEqual(esperado, calculado);   // comparação em tempo constante
        } catch (IllegalArgumentException e) {
            return false;   // texto guardado malformado
        }
    }

    private static byte[] calcular(char[] senha, byte[] sal, int iteracoes) {
        try {
            PBEKeySpec especificacao = new PBEKeySpec(senha, sal, iteracoes, BITS_DO_HASH);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(especificacao).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("algoritmo PBKDF2 indisponivel", e);
        }
    }
}
