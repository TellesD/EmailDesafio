package com.example.email.utils;

import java.util.Locale;
import java.util.regex.Pattern;

public final class ValidationRules {
    private ValidationRules() {}

    // permitido: a-z A-Z 0-9 - _ @  (sem ponto) e precisa ter 1 @
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9_-]+@[A-Za-z0-9_-]+$");
    private static final Pattern FOLDER = Pattern.compile("^[A-Za-z0-9_-]+$");

    public static String normalizeMailbox(String raw) {
        if (raw == null) return null;
        return raw.toLowerCase(Locale.ROOT);
    }

    public static void validateMailboxEmail(String raw) {
        if (raw == null || raw.isBlank()) throw new IllegalArgumentException("Mailbox inválida.");
        if (raw.length() > 100) throw new IllegalArgumentException("Mailbox inválida.");
        if (!EMAIL.matcher(raw).matches()) throw new IllegalArgumentException("Mailbox inválida.");
    }

    public static void validateEmail(String raw, String fieldName) {
        if (raw == null || raw.isBlank()) throw new IllegalArgumentException(fieldName + " inválido.");
        if (raw.length() > 100) throw new IllegalArgumentException(fieldName + " inválido.");
        if (!EMAIL.matcher(raw).matches()) throw new IllegalArgumentException(fieldName + " inválido.");
    }

    public static void validateFolderName(String raw) {
        if (raw == null || raw.isBlank()) throw new IllegalArgumentException("Pasta inválida.");
        if (raw.length() > 100) throw new IllegalArgumentException("Pasta inválida.");
        if (!FOLDER.matcher(raw).matches()) throw new IllegalArgumentException("Pasta inválida.");
    }

    public static void validateSubject(String subject) {
        if (subject != null && subject.length() > 50) throw new IllegalArgumentException("Assunto inválido.");
    }
}