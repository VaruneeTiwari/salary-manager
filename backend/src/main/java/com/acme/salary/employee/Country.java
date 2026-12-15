package com.acme.salary.employee;

import java.util.Locale;

/** Countries ACME operates in. The currency is a property of the country, so inconsistent pairs cannot exist. */
public enum Country {
    US("United States", "USD"),
    IN("India", "INR"),
    GB("United Kingdom", "GBP"),
    DE("Germany", "EUR"),
    FR("France", "EUR"),
    CA("Canada", "CAD"),
    AU("Australia", "AUD"),
    SG("Singapore", "SGD"),
    JP("Japan", "JPY"),
    BR("Brazil", "BRL");

    private final String displayName;
    private final String currency;

    Country(String displayName, String currency) {
        this.displayName = displayName;
        this.currency = currency;
    }

    public String displayName() {
        return displayName;
    }

    public String currency() {
        return currency;
    }

    public static Country fromCode(String code) {
        if (code == null || code.isBlank()) {
            throw new InvalidCountryException(code);
        }
        try {
            return valueOf(code.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new InvalidCountryException(code);
        }
    }
}
