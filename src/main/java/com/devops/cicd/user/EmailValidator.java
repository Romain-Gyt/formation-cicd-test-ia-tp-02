package com.devops.cicd.user;

public final class EmailValidator {

    private EmailValidator() {
        // utility class
    }

    /**
     * Règles :
     * - email non null
     * - non vide après trim
     * - exactement un '@'
     * - au moins un '.' après le '@'
     */
    public static boolean isValid(String email) {
        if (email == null) {
            return false;
        }

        String e = email.trim();
        if (e.isEmpty()) {
            return false;
        }

        int atIndex = e.indexOf('@');
        if (atIndex <= 0) {
            return false; // pas de '@' ou '@' en première position
        }

        if (e.indexOf('@', atIndex + 1) != -1) {
            return false; // plus d'un '@'
        }

        int dotAfterAt = e.indexOf('.', atIndex + 1);
        return dotAfterAt != -1 && dotAfterAt < e.length() - 1;
    }
}
