package domain;

import java.util.Locale;

public record Email(String value) {

    public static Email forRegistration(String input) {
        if (input == null) {
            throw invalidEmail();
        }

        String text = input.trim();
        int at = text.indexOf('@');

        if (at <= 0 || at != text.lastIndexOf('@')) {
            throw invalidEmail();
        }

        int dot = text.indexOf('.', at + 2);

        if (dot < 0 || dot >= text.length() - 1) {
            throw invalidEmail();
        }

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);

            if (ch == ' ' || (ch >= '\t' && ch <= '\r')) {
                throw invalidEmail();
            }
        }

        return new Email(text.toLowerCase(Locale.ROOT));
    }

    public boolean matchesIgnoreCase(String candidate) {
        return value != null && value.equalsIgnoreCase(candidate);
    }

    private static IllegalArgumentException invalidEmail() {
        return new IllegalArgumentException(
                "Please enter a valid email.");
    }
}