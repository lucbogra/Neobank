package com.neobank.application.queries;

import com.neobank.application.queries.dto.TransactionSummary;
import com.neobank.domain.transaction.Transaction;
import com.neobank.domain.transaction.TransactionStatus;
import com.neobank.domain.transaction.TransactionType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class TransactionQueryService {

    // Convertir une Transaction en TransactionSummary (DTO)
    private TransactionSummary toSummary(Transaction t) {
        return new TransactionSummary(
                t.getId(),
                t.getAmount(),
                t.getType(),
                t.getStatus(),
                t.getCreated_at()
        );
    }

   // Récupérer toutes les transactions complétées, triées par montant décroissant
    public List<TransactionSummary> getCompletedSortedAmount(List<Transaction> transactions) {
        return transactions.stream()
                .filter(t -> t.getStatus() == TransactionStatus.COMPLETED)
                .sorted(Comparator.comparing(Transaction::getAmount).reversed())
                .map(this::toSummary)
                .collect(Collectors.toList());
    }

    //Calculer le total des montants par type de transaction
    public Map<TransactionType, BigDecimal> totalByType(List<Transaction> transactions) {
        return transactions.stream()
                .filter(Transaction::isCompleted)
                .collect(Collectors.groupingBy(
                        Transaction::getType,
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                Transaction::getAmount,
                                BigDecimal::add
                        )
                ));
    }

    //Trouver la transaction la plus élevée (Optional — peut ne pas exister)
    public Optional<TransactionSummary> findLargest(List<Transaction> transactions) {
        return transactions.stream()
                .filter(Transaction::isCompleted)
                .max(Comparator.comparing(Transaction::getAmount))
                .map(this::toSummary);
    }

    //Calculer le cashback total gagné (1% à 5% selon le montant)
    public BigDecimal calculateTotalCashback(List<Transaction> transactions, BigDecimal cashbackRate) {
        return transactions.stream()
                .filter(Transaction::isCompleted)
                .filter(t -> t.getType() == TransactionType.TRANSFER || t.getType() == TransactionType.WITHDRAWAL)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .multiply(cashbackRate)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
    }
}
