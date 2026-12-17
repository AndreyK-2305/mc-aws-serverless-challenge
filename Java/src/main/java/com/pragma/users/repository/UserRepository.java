package com.pragma.users.repository;

import com.pragma.users.model.User;

import java.util.List;

public interface UserRepository {

    List<User> getUsers();

    User createUser(User user);
}