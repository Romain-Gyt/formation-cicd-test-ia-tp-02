package com.devops.cicd.user;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserServiceTest {

    private static final String STRONG_PASSWORD = "Abcd123!";
    private final UserService service = new UserService();

    @Test
    void register_shouldReturnCreatedUser_whenValid() {
        User user = service.register("  alice@test.com  ", STRONG_PASSWORD, Role.ADMIN);

        assertNotNull(user);
        assertEquals("alice@test.com", user.getEmail());
        assertEquals(STRONG_PASSWORD, user.getPassword());
        assertEquals(Role.ADMIN, user.getRole());
        assertTrue(user.canAccessAdminArea());
    }

    @Test
    void register_shouldPropagateValidationErrors() {
        IllegalArgumentException emailEx = assertThrows(
                IllegalArgumentException.class,
                () -> service.register("invalid", STRONG_PASSWORD, Role.USER)
        );
        assertEquals("email must be valid", emailEx.getMessage());

        IllegalArgumentException pwdEx = assertThrows(
                IllegalArgumentException.class,
                () -> service.register("alice@test.com", "weak", Role.USER)
        );
        assertEquals("password must be strong", pwdEx.getMessage());

        IllegalArgumentException roleEx = assertThrows(
                IllegalArgumentException.class,
                () -> service.register("alice@test.com", STRONG_PASSWORD, null)
        );
        assertEquals("role must not be null", roleEx.getMessage());
    }
}