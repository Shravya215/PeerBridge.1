package com.peerbridge.app.auth;

/**
 * Lab Program 5 password rules:
 * uppercase and lowercase letters, letters and numbers, a special character,
 * and a minimum length (default 8).
 */
public final class PasswordValidator {

    public static final int DEFAULT_MIN_LENGTH = 8;

    private PasswordValidator() {
    }

    public static boolean hasMinLength(String p) {
        return p.length() >= DEFAULT_MIN_LENGTH;
    }

    public static boolean hasUpperAndLower(String p) {
        boolean upper = false, lower = false;
        for (char c : p.toCharArray()) {
            if (Character.isUpperCase(c)) upper = true;
            if (Character.isLowerCase(c)) lower = true;
        }
        return upper && lower;
    }

    public static boolean hasLettersAndNumbers(String p) {
        boolean letter = false, digit = false;
        for (char c : p.toCharArray()) {
            if (Character.isLetter(c)) letter = true;
            if (Character.isDigit(c)) digit = true;
        }
        return letter && digit;
    }

    public static boolean hasSpecialChar(String p) {
        for (char c : p.toCharArray()) {
            if (!Character.isLetterOrDigit(c) && !Character.isWhitespace(c)) return true;
        }
        return false;
    }

    /** @return the first rule that fails, or null when the password is valid */
    public static String validate(String p) {
        if (!hasUpperAndLower(p)) return "Password should contain uppercase and lowercase letters";
        if (!hasLettersAndNumbers(p)) return "Password should contain letters and numbers";
        if (!hasSpecialChar(p)) return "Password should contain special characters";
        if (!hasMinLength(p)) return "Minimum length of the password is " + DEFAULT_MIN_LENGTH;
        return null;
    }
}
