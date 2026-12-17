package com.pragma.users.messaging;

import com.pragma.users.model.User;

public interface UserEventPublisher {

    void publish(User user);
}