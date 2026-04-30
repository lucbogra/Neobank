package com.neobank.domain.cashback;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class FixedRateCashbackPolicy implements CashbackPolicy {

    private final BigDecimal rate;

    public FixedRateCashbackPolicy(BigDecimal rate) {
        if(rate.compareTo(BigDecimal.ONE) < 0 || rate.compareTo(new BigDecimal("5")) > 0) {
            throw new IllegalArgumentException("Le taux doit être entre 1% et 5%");
        }

        this.rate = rate;
    }

    @Override
    public BigDecimal calculate(BigDecimal transactionAmount) {
        return transactionAmount.multiply(rate).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
    }

    @Override
    public String description() {
        return "taux fixe de " + rate + "%";
    }
}
