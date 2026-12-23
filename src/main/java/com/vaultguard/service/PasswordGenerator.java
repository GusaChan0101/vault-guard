package com.vaultguard.service;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PasswordGenerator {

    private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS    = "0123456789";
    private static final String SYMBOLS   = "!@#$%^&*()_+-=[]{}|;:,.<>?";

    private final SecureRandom random = new SecureRandom();

    public String generate(int length, boolean uppercase, boolean lowercase, boolean digits, boolean symbols) {
        StringBuilder charset = new StringBuilder();
        List<Character> required = new ArrayList<>();

        if (uppercase) { charset.append(UPPERCASE); required.add(randomFrom(UPPERCASE)); }
        if (lowercase) { charset.append(LOWERCASE); required.add(randomFrom(LOWERCASE)); }
        if (digits)    { charset.append(DIGITS);    required.add(randomFrom(DIGITS)); }
        if (symbols)   { charset.append(SYMBOLS);   required.add(randomFrom(SYMBOLS)); }

        if (charset.isEmpty()) throw new IllegalArgumentException("Selecione ao menos um tipo de caractere.");

        // Cada tipo selecionado reserva ao menos um caractere no resultado. Se o
        // comprimento pedido for menor que o numero de tipos, a senha gerada sairia
        // MAIOR que o solicitado — rejeitamos para honrar sempre o comprimento exato.
        if (length < required.size()) {
            throw new IllegalArgumentException(
                "Comprimento (" + length + ") menor que o numero de tipos selecionados ("
                + required.size() + ").");
        }

        List<Character> result = new ArrayList<>(required);
        while (result.size() < length) {
            result.add(charset.charAt(random.nextInt(charset.length())));
        }
        Collections.shuffle(result, random);

        StringBuilder sb = new StringBuilder();
        for (char c : result) sb.append(c);
        return sb.toString();
    }

    private char randomFrom(String charset) {
        return charset.charAt(random.nextInt(charset.length()));
    }
}
