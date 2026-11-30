package com.digitalverification.service;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordService {

    private static final int MIN_PASSWORD_LENGTH = 8;

    public boolean isValidPasswordPattern(String rawPassword) {

        if (rawPassword == null || rawPassword.trim().isEmpty()) {
            return false;
        }

        return rawPassword.length() >= MIN_PASSWORD_LENGTH;
    }

    public String hashPassword(String rawPassword) {

        if (!isValidPasswordPattern(rawPassword)) {
            throw new IllegalArgumentException(
                    "Password must be at least " + MIN_PASSWORD_LENGTH + " characters long."
            );
        }

        return BCrypt.hashpw(rawPassword, BCrypt.gensalt(10));
    }

    public boolean checkPassword(String rawPassword, String hashedPassword) {

        if (rawPassword == null || rawPassword.isEmpty()
                || hashedPassword == null || hashedPassword.isEmpty()) {
            return false;
        }

        try {
            return BCrypt.checkpw(rawPassword, hashedPassword);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}