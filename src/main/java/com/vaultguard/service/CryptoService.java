package com.vaultguard.service;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

public class CryptoService {

    private static final String KDF = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 310_000; // recomendacao OWASP 2023
    private static final int KEY_BITS = 256;
    private static final int SALT_BYTES = 16;
    private static final int IV_BYTES = 12;
    private static final int TAG_BITS = 128;
    private static final String VERIFICATION = "VAULT_GUARD_OK";

    public SecretKey deriveKey(char[] password, byte[] salt) throws Exception {
        SecretKeyFactory factory = SecretKeyFactory.getInstance(KDF);
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_BITS);
        try {
            return new SecretKeySpec(factory.generateSecret(spec).getEncoded(), "AES");
        } finally {
            // Zera a copia interna da senha mantida pelo PBEKeySpec assim que a
            // chave e derivada, reduzindo o tempo em que a senha mestra fica em memoria.
            spec.clearPassword();
        }
    }

    public byte[] generateSalt() {
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);
        return salt;
    }

    public String createVerificationToken(SecretKey key) throws Exception {
        return encrypt(VERIFICATION, key);
    }

    public boolean verify(SecretKey key, String token) {
        try {
            return VERIFICATION.equals(decrypt(token, key));
        } catch (Exception e) {
            // AES-GCM falhou na autenticacao = chave errada
            return false;
        }
    }

    public String encrypt(String plaintext, SecretKey key) throws Exception {
        byte[] iv = new byte[IV_BYTES];
        new SecureRandom().nextBytes(iv);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
        byte[] ct = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

        byte[] result = new byte[IV_BYTES + ct.length];
        System.arraycopy(iv, 0, result, 0, IV_BYTES);
        System.arraycopy(ct, 0, result, IV_BYTES, ct.length);
        return Base64.getEncoder().encodeToString(result);
    }

    public String decrypt(String encoded, SecretKey key) throws Exception {
        byte[] data = Base64.getDecoder().decode(encoded);
        byte[] iv = new byte[IV_BYTES];
        byte[] ct = new byte[data.length - IV_BYTES];

        System.arraycopy(data, 0, iv, 0, IV_BYTES);
        System.arraycopy(data, IV_BYTES, ct, 0, ct.length);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
        return new String(cipher.doFinal(ct), StandardCharsets.UTF_8);
    }
}
