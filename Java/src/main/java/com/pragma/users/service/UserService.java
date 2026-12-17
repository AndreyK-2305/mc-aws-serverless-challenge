package com.pragma.users.service;

import com.pragma.users.model.User;
import com.pragma.users.repository.UserRepository;

import java.util.List;

public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> getUsers() {
        return userRepository.getUsers();
    }

    public User createUser(User user) {
        return userRepository.createUser(user);
    }
}