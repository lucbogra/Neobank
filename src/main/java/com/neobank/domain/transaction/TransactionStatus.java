package com.neobank.domain.transaction;

public enum TransactionStatus {
    PENDING,    // en attente de traitement
    COMPLETED,  // exécutée avec succès
    FAILED;     // échouée

    public boolean isTerminal() {
        return this == COMPLETED || this == FAILED;
    }
}
