package com.neobank.domain.identity;

public enum UserStatus {
    PENDING,
    ACTIVE,
    SUSPENDED;

    public boolean canTransact() {
        return this == ACTIVE;
    }
}
