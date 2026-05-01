package com.devops.multitool.controller;

import java.security.SecureRandom;

/**
 * Controller for the Password Generator tool.
 * Generates secure random passwords with configurable options.
 */
public class PasswordController {

    private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String NUMBERS = "0123456789";
    private static final String SYMBOLS = "!@#$%^&*()-_=+[]{}|;:',.<>?/~`";

    private final SecureRandom random = new SecureRandom();

    /**
     * Generates a random password with the specified options.
     *
     * @param length       desired password length
     * @param useUppercase include uppercase letters
     * @param useNumbers   include numbers
     * @param useSymbols   include special symbols
     * @return generated password
     */
    public String generatePassword(int length, boolean useUppercase, boolean useNumbers, boolean useSymbols) {
        if (length < 1) {
            throw new IllegalArgumentException("Password length must be at least 1");
        }

        StringBuilder charPool = new StringBuilder(LOWERCASE);

        if (useUppercase) charPool.append(UPPERCASE);
        if (useNumbers) charPool.append(NUMBERS);
        if (useSymbols) charPool.append(SYMBOLS);

        String pool = charPool.toString();
        StringBuilder password = new StringBuilder(length);

        // Ensure at least one character from each selected category
        password.append(LOWERCASE.charAt(random.nextInt(LOWERCASE.length())));
        if (useUppercase && length > 1)
            password.append(UPPERCASE.charAt(random.nextInt(UPPERCASE.length())));
        if (useNumbers && length > 2)
            password.append(NUMBERS.charAt(random.nextInt(NUMBERS.length())));
        if (useSymbols && length > 3)
            password.append(SYMBOLS.charAt(random.nextInt(SYMBOLS.length())));

        // Fill the rest randomly
        while (password.length() < length) {
            password.append(pool.charAt(random.nextInt(pool.length())));
        }

        // Shuffle the result
        char[] chars = password.toString().toCharArray();
        for (int i = chars.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            char temp = chars[i];
            chars[i] = chars[j];
            chars[j] = temp;
        }

        return new String(chars);
    }

    /**
     * Evaluates password strength.
     */
    public String evaluateStrength(String password) {
        int score = 0;
        if (password.length() >= 8) score++;
        if (password.length() >= 12) score++;
        if (password.length() >= 16) score++;
        if (password.matches(".*[A-Z].*")) score++;
        if (password.matches(".*[0-9].*")) score++;
        if (password.matches(".*[^a-zA-Z0-9].*")) score++;

        if (score <= 2) return "Weak";
        if (score <= 4) return "Medium";
        return "Strong";
    }
}
