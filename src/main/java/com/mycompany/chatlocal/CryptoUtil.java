package com.mycompany.chatlocal;

import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;

public class CryptoUtil {
    private static final String PBKDF2_ALGO = "PBKDF2WithHmacSHA256";
    private static final String CIPHER_ALGO = "AES/GCM/NoPadding";
    private static final int GCM_TAG_BITS = 128;
    private static final int IV_BYTES = 12;
    private static final int ITERATIONS = 65536;
    private static final byte[] SALT_FIXO = "chat-local-sala-privada-v1".getBytes(StandardCharsets.UTF_8);

    private static final SecureRandom RANDOM = new SecureRandom();

    public static SecretKeySpec derivarChave(String senhaSala) throws Exception {
        KeySpec spec = new PBEKeySpec(senhaSala.toCharArray(), SALT_FIXO, ITERATIONS, 256);
        SecretKeyFactory factory = SecretKeyFactory.getInstance(PBKDF2_ALGO);
        byte[] keyBytes = factory.generateSecret(spec).getEncoded();
        return new SecretKeySpec(keyBytes, "AES");
    }

    public static String tokenAutenticacao(String senhaSala) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] hash = md.digest(("AUTH:" + senhaSala).getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(hash);
    }

    public static String cifrar(String textoClaro, SecretKeySpec chave) throws Exception {
        byte[] iv = new byte[IV_BYTES];
        RANDOM.nextBytes(iv);

        Cipher cipher = Cipher.getInstance(CIPHER_ALGO);
        cipher.init(Cipher.ENCRYPT_MODE, chave, new GCMParameterSpec(GCM_TAG_BITS, iv));
        byte[] cifrado = cipher.doFinal(textoClaro.getBytes(StandardCharsets.UTF_8));

        byte[] combinado = new byte[iv.length + cifrado.length];
        System.arraycopy(iv, 0, combinado, 0, iv.length);
        System.arraycopy(cifrado, 0, combinado, iv.length, cifrado.length);

        return Base64.getEncoder().encodeToString(combinado);
    }

    public static String decifrar(String payloadBase64, SecretKeySpec chave) throws Exception {
        byte[] combinado = Base64.getDecoder().decode(payloadBase64);
        if (combinado.length <= IV_BYTES) {
            throw new IllegalArgumentException("Pacote inválido");
        }

        byte[] iv = new byte[IV_BYTES];
        byte[] cifrado = new byte[combinado.length - IV_BYTES];
        System.arraycopy(combinado, 0, iv, 0, IV_BYTES);
        System.arraycopy(combinado, IV_BYTES, cifrado, 0, cifrado.length);

        Cipher cipher = Cipher.getInstance(CIPHER_ALGO);
        cipher.init(Cipher.DECRYPT_MODE, chave, new GCMParameterSpec(GCM_TAG_BITS, iv));
        byte[] claro = cipher.doFinal(cifrado);

        return new String(claro, StandardCharsets.UTF_8);
    }
}
