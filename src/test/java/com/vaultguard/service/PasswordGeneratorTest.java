package com.vaultguard.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordGeneratorTest {

    private final PasswordGenerator gen = new PasswordGenerator();

    @Test
    void generatedPasswordHasCorrectLength() {
        String pw = gen.generate(20, true, true, true, true);
        assertEquals(20, pw.length());
    }

    @Test
    void containsUppercase() {
        String pw = gen.generate(20, true, false, false, false);
        assertTrue(pw.chars().anyMatch(Character::isUpperCase));
    }

    @Test
    void containsLowercase() {
        String pw = gen.generate(20, false, true, false, false);
        assertTrue(pw.chars().anyMatch(Character::isLowerCase));
    }

    @Test
    void containsDigits() {
        String pw = gen.generate(20, false, false, true, false);
        assertTrue(pw.chars().anyMatch(Character::isDigit));
    }

    @Test
    void containsSymbols() {
        String pw = gen.generate(20, false, false, false, true);
        assertTrue(pw.chars().anyMatch(c -> !Character.isLetterOrDigit(c)));
    }

    @Test
    void allTypesWhenAllEnabled() {
        String pw = gen.generate(20, true, true, true, true);
        assertTrue(pw.chars().anyMatch(Character::isUpperCase));
        assertTrue(pw.chars().anyMatch(Character::isLowerCase));
        assertTrue(pw.chars().anyMatch(Character::isDigit));
        assertTrue(pw.chars().anyMatch(c -> !Character.isLetterOrDigit(c)));
    }

    @Test
    void throwsWhenNoTypeSelected() {
        assertThrows(IllegalArgumentException.class,
            () -> gen.generate(16, false, false, false, false));
    }

    @Test
    void throwsWhenLengthSmallerThanSelectedTypes() {
        // 4 tipos selecionados mas comprimento 3 — sem validacao a senha sairia
        // com 4 caracteres (maior que o pedido).
        assertThrows(IllegalArgumentException.class,
            () -> gen.generate(3, true, true, true, true));
    }

    @Test
    void honorsExactLengthWhenEqualToSelectedTypes() {
        String pw = gen.generate(4, true, true, true, true);
        assertEquals(4, pw.length());
        assertTrue(pw.chars().anyMatch(Character::isUpperCase));
        assertTrue(pw.chars().anyMatch(Character::isLowerCase));
        assertTrue(pw.chars().anyMatch(Character::isDigit));
        assertTrue(pw.chars().anyMatch(c -> !Character.isLetterOrDigit(c)));
    }

    @Test
    void differentCallsProduceDifferentResults() {
        String a = gen.generate(20, true, true, true, true);
        String b = gen.generate(20, true, true, true, true);
        assertNotEquals(a, b, "SecureRandom deve gerar senhas distintas");
    }
}
