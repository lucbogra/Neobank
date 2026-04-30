package com.neobank.domain.account;

import java.math.BigDecimal;

public interface DepositCapable {
    void deposit(BigDecimal amount);
}
