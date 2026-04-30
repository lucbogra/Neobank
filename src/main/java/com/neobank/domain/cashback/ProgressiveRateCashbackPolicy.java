package com.neobank.domain.cashback;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ProgressiveRateCashbackPolicy implements CashbackPolicy {

    private static final BigDecimal LOW_THRESHOLD  = new BigDecimal("500");
    private static final BigDecimal HIGH_THRESHOLD = new BigDecimal("2000");
    private static final BigDecimal RATE_LOW       = new BigDecimal("1");
    private static final BigDecimal RATE_MID       = new BigDecimal("3");
    private static final BigDecimal RATE_HIGH      = new BigDecimal("5");

    @Override
    public BigDecimal calculate(BigDecimal transactionAmount) {
        BigDecimal rate = resolveRate(transactionAmount);
        return transactionAmount.multiply(rate).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal resolveRate(BigDecimal amount) {
        if(amount.compareTo(LOW_THRESHOLD) < 0) return RATE_LOW;
        if (amount.compareTo(HIGH_THRESHOLD) <= 0) return RATE_MID;
        return RATE_HIGH;
    }

    @Override
    public String description() {
        return "Taux progressif : 1% / 3% / 5%";
    }
}
