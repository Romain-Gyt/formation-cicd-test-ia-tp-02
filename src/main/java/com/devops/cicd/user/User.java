package com.devops.cicd.user;

import com.devops.cicd.PasswordPolicy;

public class User {

    private final String email;
    private final String password;
    private final Role role;

    public User(String email, String password, Role role) {
        if (email == null) {
            throw new IllegalArgumentException("email must be valid");
        }

        String normalizedEmail = email.trim();
        if (!EmailValidator.isValid(normalizedEmail)) {
            throw new IllegalArgumentException("email must be valid");
        }

        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("password must be strong");
        }
        if (!PasswordPolicy.isStrong(password)) {
            throw new IllegalArgumentException("password must be strong");
        }

        if (role == null) {
            throw new IllegalArgumentException("role must not be null");
        }

        this.email = normalizedEmail;
        this.password = password;
        this.role = role;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public Role getRole() {
        return role;
    }

    public boolean canAccessAdminArea() {
        return role == Role.ADMIN;
    }
}
