package com.vaultguard.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;

import static org.junit.jupiter.api.Assertions.*;

class CryptoServiceTest {

    private CryptoService crypto;
    private SecretKey key;

    @BeforeEach
    void setUp() throws Exception {
        crypto = new CryptoService();
        byte[] salt = crypto.generateSalt();
        key = crypto.deriveKey("senha-de-teste-123".toCharArray(), salt);
    }

    @Test
    void encryptDecryptRoundtrip() throws Exception {
        String plaintext = "minha-senha-secreta";
        String encrypted = crypto.encrypt(plaintext, key);
        assertEquals(plaintext, crypto.decrypt(encrypted, key));
    }

    @Test
    void encryptedOutputDiffersFromInput() throws Exception {
        String plaintext = "minha-senha-secreta";
        assertNotEquals(plaintext, crypto.encrypt(plaintext, key));
    }

    @Test
    void sameInputProducesDifferentCiphertexts() throws Exception {
        String plaintext = "minha-senha-secreta";
        String a = crypto.encrypt(plaintext, key);
        String b = crypto.encrypt(plaintext, key);
        assertNotEquals(a, b, "IV aleatorio deve gerar ciphertexts distintos");
    }

    @Test
    void wrongKeyFailsDecryption() throws Exception {
        String encrypted = crypto.encrypt("valor-secreto", key);
        byte[] otherSalt = crypto.generateSalt();
        SecretKey otherKey = crypto.deriveKey("outra-senha".toCharArray(), otherSalt);
        assertThrows(Exception.class, () -> crypto.decrypt(encrypted, otherKey));
    }

    @Test
    void verifyTokenSucceedsWithCorrectKey() throws Exception {
        String token = crypto.createVerificationToken(key);
        assertTrue(crypto.verify(key, token));
    }

    @Test
    void verifyTokenFailsWithWrongKey() throws Exception {
        String token = crypto.createVerificationToken(key);
        byte[] otherSalt = crypto.generateSalt();
        SecretKey otherKey = crypto.deriveKey("senha-errada".toCharArray(), otherSalt);
        assertFalse(crypto.verify(otherKey, token));
    }
}
