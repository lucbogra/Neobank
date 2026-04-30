package com.neobank.application.commands;

public record CreateUserCommand (
        String fullName,
        String email,
        String phone
) {
    public CreateUserCommand {
        if(fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Le nom complet est obligatoire");
        }
        if(email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Email invalide");
        }
        if(phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Le téléphone est obligatoire");
        }
    }
}
