package com.acme.salary.insights;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.List;

/** Pure statistics over salary amounts. No Spring, no database: trivially testable. */
public record SalaryStatistics(long count, BigDecimal min, BigDecimal max, BigDecimal average, BigDecimal median) {

    private static final int SCALE = 2;
    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(SCALE);
    private static final BigDecimal TWO = BigDecimal.valueOf(2);

    public static SalaryStatistics of(Collection<BigDecimal> amounts) {
        if (amounts.isEmpty()) {
            return new SalaryStatistics(0, ZERO, ZERO, ZERO, ZERO);
        }
        List<BigDecimal> sorted = amounts.stream().sorted().toList();
        BigDecimal sum = sorted.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return new SalaryStatistics(
                sorted.size(),
                sorted.get(0).setScale(SCALE, RoundingMode.HALF_UP),
                sorted.get(sorted.size() - 1).setScale(SCALE, RoundingMode.HALF_UP),
                sum.divide(BigDecimal.valueOf(sorted.size()), SCALE, RoundingMode.HALF_UP),
                median(sorted));
    }

    private static BigDecimal median(List<BigDecimal> sorted) {
        int middle = sorted.size() / 2;
        if (sorted.size() % 2 == 1) {
            return sorted.get(middle).setScale(SCALE, RoundingMode.HALF_UP);
        }
        return sorted.get(middle - 1).add(sorted.get(middle)).divide(TWO, SCALE, RoundingMode.HALF_UP);
    }
}
