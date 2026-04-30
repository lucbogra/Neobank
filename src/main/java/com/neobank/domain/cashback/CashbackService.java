package com.neobank.domain.cashback;

import java.math.BigDecimal;

public class CashbackService {

    private final CashbackPolicy policy;

    public CashbackService(CashbackPolicy policy) {
        this.policy = policy;
    }

    public BigDecimal computeCashback(BigDecimal amount) {
        return this.policy.calculate(amount);
    }

    public String getPolicyDescription() {
        return policy.description();
    }
}
