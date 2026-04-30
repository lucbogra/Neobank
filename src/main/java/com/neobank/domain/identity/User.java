package com.neobank.domain.identity;

import java.time.LocalDateTime;
import java.util.UUID;

public class User {
    private final UUID id;
    private String fullName;
    private String email;
    private String phone;
    private UserStatus status;
    private final LocalDateTime created_at;

    // Constructeur privé — on passe par la factory method
    private User(final UUID id, final String fullName, final String email, final String phone, LocalDateTime created_at) {
        this.id =id;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.status = UserStatus.PENDING;
        this.created_at = created_at;
    }

    // Factory method — point d'entrée unique pour créer un User
    public static User create(String fullName, String email, String phone) {
        return new User(
                UUID.randomUUID(),
                fullName,
                email,
                phone,
                LocalDateTime.now()
        );
    }

    public void activate() {
        if(this.status != UserStatus.PENDING) {
            throw new IllegalStateException( "Seul un utilisateur PENDING peut être activé.");
        }
        this.status = UserStatus.ACTIVE;
    }

    public void suspend() {
        if(this.status == UserStatus.SUSPENDED) {
            throw new IllegalStateException( "L'utilisateur est déjà suspendu" );
        }
        this.status = UserStatus.SUSPENDED;
    }

    public boolean canTransact() {
        return this.status.canTransact();
    }

    // Getters (pas de setters — on passe par les méthodes métier)
    public UUID getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public UserStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreated_at() {
        return created_at;
    }

    @Override
    public String toString() {
        return "User{id=" + id +
                ", fullName='" + fullName + '\'' +
                ", status=" + status + '}';
    }
}
