package com.neobank.domain.account;

import java.math.BigDecimal;

public interface WithdrawCapable {
    void withdraw(BigDecimal amount);
}
