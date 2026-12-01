package com.devops.cicd.user;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    // Un mot de passe "strong" de référence pour les tests
    private static final String STRONG_PWD = "Abcd123!";

    @Test
    void should_trim_email_before_storage() {
        User user = new User("  alice@test.com  ", STRONG_PWD, Role.USER);
        assertEquals("alice@test.com", user.getEmail());
    }

    @Test
    void should_not_modify_or_trim_password() {
        String pwd = " Abcd123! "; // espaces volontaires pour vérifier l'absence de trim()
        User user = new User("alice@test.com", pwd, Role.USER);
        assertEquals(pwd, user.getPassword());
    }

    @Test
    void should_allow_admin_access_only_for_admin_role() {
        User admin = new User("admin@test.com", STRONG_PWD, Role.ADMIN);
        User user = new User("user@test.com", STRONG_PWD, Role.USER);

        assertTrue(admin.canAccessAdminArea());
        assertFalse(user.canAccessAdminArea());
    }

    // --------------------
    // Email validation
    // --------------------
    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {
            "", "   ", "alice", "alice@", "@test.com", "alice@test", "alice@@test.com", "alice.smith@domain"
    })
    void should_reject_invalid_emails(String email) {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> new User(email, STRONG_PWD, Role.USER)
        );
        assertEquals("email must be valid", ex.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "alice@test.com",
            "bob.smith@company.io"
    })
    void should_accept_valid_emails(String email) {
        User user = new User(email, STRONG_PWD, Role.USER);
        assertEquals(email.trim(), user.getEmail());
    }

    // --------------------
    // Password validation
    // --------------------
    @Test
    void should_reject_null_password() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> new User("alice@test.com", null, Role.USER)
        );
        assertEquals("password must be strong", ex.getMessage());
    }

    @Test
    void should_reject_blank_password() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> new User("alice@test.com", "   ", Role.USER)
        );
        assertEquals("password must be strong", ex.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "abcdefg1!",   // pas de majuscule
            "ABCDEFG1!",   // pas de minuscule
            "Abcdefg!",    // pas de chiffre
            "Abcdefg1",    // pas spécial
            "Ab1!"         // trop court
    })
    void should_reject_weak_passwords(String pwd) {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> new User("alice@test.com", pwd, Role.USER)
        );
        assertEquals("password must be strong", ex.getMessage());
    }

    // --------------------
    // Role validation
    // --------------------
    @Test
    void should_reject_null_role() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> new User("alice@test.com", STRONG_PWD, null)
        );
        assertEquals("role must not be null", ex.getMessage());
    }
}