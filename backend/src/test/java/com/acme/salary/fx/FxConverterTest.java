package com.acme.salary.fx;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class FxConverterTest {

    private final FxConverter fx = new FxConverter();

    @Test
    void usdStaysUnchanged() {
        assertThat(fx.toUsd(new BigDecimal("1000.00"), "USD")).isEqualByComparingTo("1000.00");
    }

    @Test
    void convertsLocalCurrencyToUsd() {
        assertThat(fx.toUsd(new BigDecimal("1200000"), "INR")).isEqualByComparingTo("14400.00");
    }

    @Test
    void convertsUsdToLocalCurrency() {
        assertThat(fx.fromUsd(new BigDecimal("14400"), "INR")).isEqualByComparingTo("1200000.00");
    }

    @Test
    void roundsToTwoDecimalsHalfUp() {
        assertThat(fx.toUsd(new BigDecimal("1.5"), "JPY")).isEqualByComparingTo("0.01");
    }

    @Test
    void rejectsUnsupportedCurrency() {
        assertThatThrownBy(() -> fx.toUsd(BigDecimal.TEN, "XYZ"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("XYZ");
    }
}
