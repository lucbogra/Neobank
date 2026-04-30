package com.neobank.application.commands;

import com.neobank.domain.identity.User;

public class WelcomeNotificationHandler {
    public void handle(User user) {
        // envoie l'email de bienvenue
        System.out.println("Email envoyé à : " + user.getEmail());
    }
}
