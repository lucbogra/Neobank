package com.neobank.application.queries.dto;

import com.neobank.domain.transaction.TransactionStatus;
import com.neobank.domain.transaction.TransactionType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

public record TransactionSummary(
        UUID id,
        BigDecimal amount,
        TransactionType type,
        TransactionStatus status,
        LocalDateTime createdAt
) {
    // Validation dans le compact constructor
    public TransactionSummary {
        if(amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Montant invalide dans le DTO.");
        }
    }

    // Méthode utilitaire sur le DTO
    public String formattedAmount() {
        return amount.setScale(2, RoundingMode.HALF_UP) + "USD";
    }
}
