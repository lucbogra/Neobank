package com.neobank.infrastructure.persistence;

import com.neobank.domain.identity.User;
import com.neobank.domain.identity.UserRepository;

import java.util.*;

public class InMemoryUserRepository implements UserRepository {

    private final Map<UUID, User> store = new HashMap<>();

    @Override
    public void save(User user) {
        store.put(user.getId(), user);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return store.values().stream().filter(u -> u.getEmail().equalsIgnoreCase(email)).findFirst();
    }

    @Override
    public List<User> findAll() {
        return List.copyOf(store.values());
    }
}
