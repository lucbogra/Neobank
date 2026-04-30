package com.neobank.domain.cashback;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

public class CashbackPolicyTest {

    @Nested
    @DisplayName("FixedRateCashbackPolicy")
    class FixedRate {

        @Test
        @DisplayName("Taux 2% sur 1000 MAD donne 20 MAD")
        void fixedRateCalculation() {
            var policy = new FixedRateCashbackPolicy(new BigDecimal("2"));
            assertThat(policy.calculate(new BigDecimal("1000"))).isEqualByComparingTo(new BigDecimal("20.00"));
        }

        @Test
        @DisplayName("Un taux inférieur à 1% lève une exception")
        void rateBelowMinThrows() {
            assertThatThrownBy(() -> new FixedRateCashbackPolicy(new BigDecimal("0.5"))).isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("Un taux supérieur à 5% lève une exception")
        void rateAboveMaxThrows() {
            assertThatThrownBy(() -> new FixedRateCashbackPolicy(new BigDecimal("6"))).isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("ProgressiveRateCashbackPolicy")
    class Progressive {
        private final CashbackPolicy policy = new ProgressiveRateCashbackPolicy();

        // @ParameterizedTest : un seul test, plusieurs jeux de données
        @ParameterizedTest(name = "{0} MAD → {1} MAD de cashback")
        @CsvSource({
                "300,   3.00",   // < 500 → 1%
                "1000, 30.00",   // entre 500 et 2000 → 3%
                "3000,150.00"    // > 2000 → 5%
        })
        @DisplayName("Calcul progressif selon les paliers")
        void progressiveCalculation(String amount, String expected) {
            assertThat(policy.calculate(new BigDecimal(amount)))
                    .isEqualByComparingTo(new BigDecimal(expected));
        }
    }
}
