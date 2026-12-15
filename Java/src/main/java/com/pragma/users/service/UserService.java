package com.pragma.users.service;

import com.pragma.users.model.User;

import java.util.List;

public class UserService {

    public List<User> getUsers() {
        return List.of(
                new User("1", "Juan Perez", "juan@example.com"),
                new User("2", "Maria Garcia", "maria@example.com"),
                new User("3", "Carlos Lopez", "carlos@example.com")
        );
    }

    public User createUser(User user) {
        return user;
    }
}