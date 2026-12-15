package com.acme.salary.fx;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

import org.springframework.stereotype.Component;

/**
 * Converts between local currencies and USD using fixed, documented rates.
 * Fixed rates are a deliberate choice: deterministic tests, no external dependency,
 * and numbers that do not change under the HR manager's feet.
 */
@Component
public class FxConverter {

    /** Units of USD for one unit of the currency. */
    static final Map<String, BigDecimal> DEFAULT_USD_RATES = Map.of(
            "USD", new BigDecimal("1"),
            "INR", new BigDecimal("0.012"),
            "GBP", new BigDecimal("1.27"),
            "EUR", new BigDecimal("1.08"),
            "CAD", new BigDecimal("0.73"),
            "AUD", new BigDecimal("0.66"),
            "SGD", new BigDecimal("0.74"),
            "JPY", new BigDecimal("0.0067"),
            "BRL", new BigDecimal("0.18"));

    private static final int MONEY_SCALE = 2;

    private final Map<String, BigDecimal> usdRates;

    public FxConverter() {
        this(DEFAULT_USD_RATES);
    }

    FxConverter(Map<String, BigDecimal> usdRates) {
        this.usdRates = Map.copyOf(usdRates);
    }

    public BigDecimal toUsd(BigDecimal amount, String currency) {
        return amount.multiply(rateFor(currency)).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    public BigDecimal fromUsd(BigDecimal usd, String currency) {
        return usd.divide(rateFor(currency), MONEY_SCALE, RoundingMode.HALF_UP);
    }

    private BigDecimal rateFor(String currency) {
        BigDecimal rate = usdRates.get(currency);
        if (rate == null) {
            throw new IllegalArgumentException("Unsupported currency: " + currency);
        }
        return rate;
    }
}
