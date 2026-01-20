package com.devops.cicd.user;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserServiceTest {

    private static final String STRONG_PASSWORD = "Abcd123!";
    private final UserService service = new UserService();

    @Test
    void register_shouldReturnCreatedUser_whenValid() {
        User user = service.register("alice@test.com", STRONG_PASSWORD, Role.USER);

        assertNotNull(user);
        assertEquals("alice@test.com", user.getEmail());
        assertEquals(STRONG_PASSWORD, user.getPassword());
        assertEquals(Role.USER, user.getRole());
        assertFalse(user.canAccessAdminArea());
    }

    @Test
    void register_shouldPropagateValidationErrors() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.register("invalid", STRONG_PASSWORD, Role.USER)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new User("invalid", "Abcd123!", Role.USER)
        );
    }
}
