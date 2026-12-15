package com.acme.salary.insights;

import java.math.BigDecimal;

/** Organisation-wide figures, normalised to USD. */
public record OrgSummary(long headcount, long countries, BigDecimal totalPayrollUsd,
                         BigDecimal averageSalaryUsd, BigDecimal medianSalaryUsd) {
}
