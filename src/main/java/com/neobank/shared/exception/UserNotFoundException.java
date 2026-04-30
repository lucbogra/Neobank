package com.neobank.shared.exception;

import java.util.UUID;

public class UserNotFoundException extends RuntimeException {

    private UUID userId;
    public UserNotFoundException(final UUID userId) {

        super("Utilisateur introuvable : " + userId);

        this.userId = userId;
    }

    public UUID getUserId() {
        return this.userId;
    }
}
