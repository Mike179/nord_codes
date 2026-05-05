package utils;

import java.security.SecureRandom;

public class TokenGenerator {

    private static final String CHARS = "0123456789ABCDEF";
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int TOKEN_LENGTH = 32;

    public static String validToken() {
        return generate(TOKEN_LENGTH);
    }

    public static String invalidToken() {
        return "123";
    }

    public static String generate(int length) {
        StringBuilder token = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            token.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
        }
        return token.toString();
    }
}