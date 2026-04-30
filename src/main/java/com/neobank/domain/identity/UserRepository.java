package com.neobank.domain.identity;

import com.neobank.shared.exception.UserNotFoundException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository {

    void save(User user);

    Optional<User> findById(UUID id);

    Optional<User> findByEmail(String email);

    List<User> findAll();

    // Méthode utilitaire qui lève l'exception si absent
    default User getById(UUID id) {
        return findById(id).orElseThrow(() -> new UserNotFoundException(id));
    }
}
