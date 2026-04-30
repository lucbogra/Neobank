package com.neobank.domain.transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class Transaction {

    private final UUID id;
    private final UUID fromAccountId;
    private final UUID toAccountId;
    private final BigDecimal amount;
    private final TransactionType type;
    private TransactionStatus status;
    private final LocalDateTime created_at;

    private Transaction(UUID id, UUID fromAccountId, UUID toAccountId, BigDecimal amount, TransactionType type, LocalDateTime created_at) {
        this.id = id;
        this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId;
        this.amount = amount;
        this.type = type;
        this.status = TransactionStatus.PENDING;
        this.created_at = created_at;
    }

    public static Transaction create(UUID fromAccountId, UUID toAccountId, BigDecimal amount, TransactionType type) {
        if(amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le montant doit être strictement positif.");
        }
        return new Transaction(
                UUID.randomUUID(),
                fromAccountId,
                toAccountId,
                amount,
                type,
                LocalDateTime.now()
        );
    }

    public void complete() {
        if (this.status != TransactionStatus.PENDING) {
            throw new IllegalStateException("Seule une transaction PENDING peut être complétée.");
        }

        this.status = TransactionStatus.COMPLETED;
    }

    public void fail() {
        if(this.status != TransactionStatus.PENDING) {
            throw new IllegalArgumentException("Seule une transaction PENDING peut échouer");
        }

        this.status = TransactionStatus.FAILED;
    }

    public boolean isCompleted() {
        return this.status == TransactionStatus.COMPLETED;
    }

    public UUID getId() {
        return id;
    }

    public UUID getFromAccountId() {
        return fromAccountId;
    }

    public UUID getToAccountId() {
        return toAccountId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public TransactionType getType() {
        return type;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreated_at() {
        return created_at;
    }
}
