package com.devops.cicd.user;

public class UserService {

    public User register(String email, String password, Role role) {
        // La logique est volontairement “thin” : le contrat est porté par User.
        return new User(email, password, role);
    }
}
