package com.acme.salary.insights;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

class SalaryStatisticsTest {

    private static List<BigDecimal> amounts(String... values) {
        return java.util.Arrays.stream(values).map(BigDecimal::new).toList();
    }

    @Test
    void medianOfOddCountIsTheMiddleValue() {
        assertThat(SalaryStatistics.of(amounts("30", "10", "20")).median()).isEqualByComparingTo("20.00");
    }

    @Test
    void medianOfEvenCountIsTheAverageOfTheTwoMiddleValues() {
        assertThat(SalaryStatistics.of(amounts("40", "10", "30", "20")).median()).isEqualByComparingTo("25.00");
    }

    @Test
    void computesMinMaxAndCount() {
        SalaryStatistics stats = SalaryStatistics.of(amounts("50", "10", "30"));

        assertThat(stats.count()).isEqualTo(3);
        assertThat(stats.min()).isEqualByComparingTo("10.00");
        assertThat(stats.max()).isEqualByComparingTo("50.00");
    }

    @Test
    void averageIsRoundedToTwoDecimalsHalfUp() {
        assertThat(SalaryStatistics.of(amounts("1", "2", "2")).average()).isEqualByComparingTo("1.67");
    }

    @Test
    void singleValueIsItsOwnMinMaxAverageAndMedian() {
        SalaryStatistics stats = SalaryStatistics.of(amounts("42"));

        assertThat(stats.min()).isEqualByComparingTo("42");
        assertThat(stats.max()).isEqualByComparingTo("42");
        assertThat(stats.average()).isEqualByComparingTo("42");
        assertThat(stats.median()).isEqualByComparingTo("42");
    }

    @Test
    void emptyInputYieldsZeroedStatistics() {
        SalaryStatistics stats = SalaryStatistics.of(List.of());

        assertThat(stats.count()).isZero();
        assertThat(stats.average()).isEqualByComparingTo("0");
        assertThat(stats.median()).isEqualByComparingTo("0");
    }
}
