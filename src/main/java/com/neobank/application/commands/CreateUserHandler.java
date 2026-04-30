package com.neobank.application.commands;

import com.neobank.domain.identity.User;
import com.neobank.domain.identity.UserRepository;

public class CreateUserHandler {

    private final UserRepository userRepository;

    public CreateUserHandler(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User handle(CreateUserCommand command) {
        User user = User.create(
                command.fullName(),
                command.email(),
                command.phone()
        );

        userRepository.save(user);
        return user;
    }
}
