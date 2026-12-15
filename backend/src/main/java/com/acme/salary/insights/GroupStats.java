package com.acme.salary.insights;

import java.math.BigDecimal;

public record GroupStats(String key, long headcount, BigDecimal min, BigDecimal max, BigDecimal average,
                         BigDecimal median) {
}
