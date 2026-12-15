package com.acme.salary.insights;

import java.math.BigDecimal;

/** Narrow read model used for analytics: only the five columns insights need. */
public record SalaryRow(String country, String department, String jobTitle, String currency, BigDecimal salary) {
}
