package com.neobank.domain.transaction;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

public class TransactionTest {

    private static final UUID FROM = UUID.randomUUID();
    private static final UUID TO   = UUID.randomUUID();

    @Nested
    @DisplayName("Création")
    class Creation {

        @Test
        @DisplayName("Une transaction créée est en statut PENDING")
        void newTransactionIsPending() {
            Transaction transaction = Transaction.create(FROM, TO, new BigDecimal("1000"), TransactionType.DEPOSIT);
            assertThat(transaction.getStatus()).isEqualTo(TransactionStatus.PENDING);
        }

        @Test
        @DisplayName("Un montant négatif lève une exception")
        void negativeAmountThrows() {
            assertThatThrownBy(() -> Transaction.create(FROM, TO, new BigDecimal("-1000"), TransactionType.DEPOSIT))
                    .isInstanceOf(IllegalArgumentException.class);

        }

        @Test
        @DisplayName("Un montant à zéro lève une exception")
        void zeroAmountThrows() {
            assertThatThrownBy(() -> Transaction.create(FROM, TO, BigDecimal.ZERO, TransactionType.DEPOSIT))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("Cycle de vie")
    class Lifecycle {

        @DisplayName("Une transaction PENDING peut être complétée")
        void pendingCanBeCompleted() {
            Transaction transaction = Transaction.create(FROM, TO, new BigDecimal("1000"), TransactionType.DEPOSIT);
            transaction.complete();
            assertThat(transaction.getStatus()).isEqualTo(TransactionStatus.COMPLETED);
        }

        @Test
        @DisplayName("Une transaction PENDING peut échouer")
        void pendingCanFail() {
            Transaction transaction = Transaction.create(FROM, TO, new BigDecimal("1000"), TransactionType.DEPOSIT);
            transaction.fail();
            assertThat(transaction.getStatus()).isEqualTo(TransactionStatus.FAILED);

        }

        @Test
        @DisplayName("Compléter une transaction déjà COMPLETED lève une exception")
        void completingCompletedThrows() {
            Transaction transaction = Transaction.create(FROM, TO, new BigDecimal("1000"), TransactionType.DEPOSIT);
            transaction.complete();
            assertThatThrownBy(transaction::complete)
                    .isInstanceOf(IllegalStateException.class);
        }
    }

}
