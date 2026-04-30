package com.neobank.domain.cashback;

import java.math.BigDecimal;

public interface CashbackPolicy {
    BigDecimal calculate(BigDecimal transactionAmount);
    String description();
}
