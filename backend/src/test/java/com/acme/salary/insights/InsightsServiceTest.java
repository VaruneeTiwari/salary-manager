package com.acme.salary.insights;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.acme.salary.employee.InvalidCountryException;
import com.acme.salary.fx.FxConverter;

@ExtendWith(MockitoExtension.class)
class InsightsServiceTest {

    private static final SalaryRow IN_ENG_1 = row("IN", "Engineering", "Software Engineer", "INR", "1200000");
    private static final SalaryRow IN_ENG_2 = row("IN", "Engineering", "Software Engineer", "INR", "1800000");
    private static final SalaryRow US_ENG = row("US", "Engineering", "Software Engineer", "USD", "100000");
    private static final SalaryRow US_SALES = row("US", "Sales", "Account Manager", "USD", "80000");

    @Mock
    private SalaryReadRepository repository;

    private InsightsService serviceWithFixture() {
        return new InsightsService(repository, new FxConverter());
    }

    private static SalaryRow row(String country, String dept, String title, String currency, String salary) {
        return new SalaryRow(country, dept, title, currency, new BigDecimal(salary));
    }

    private static GroupStats group(PayInsight insight, String key) {
        return insight.groups().stream().filter(g -> g.key().equals(key)).findFirst().orElseThrow();
    }

    @Test
    void summaryIsNormalisedToUsd() {
        when(repository.findAllSalaryRows()).thenReturn(List.of(IN_ENG_1, IN_ENG_2, US_ENG, US_SALES));

        OrgSummary summary = serviceWithFixture().summary();

        assertThat(summary.headcount()).isEqualTo(4);
        assertThat(summary.countries()).isEqualTo(2);
        assertThat(summary.totalPayrollUsd()).isEqualByComparingTo("216000.00");   // 14400 + 21600 + 100000 + 80000
        assertThat(summary.averageSalaryUsd()).isEqualByComparingTo("54000.00");
        assertThat(summary.medianSalaryUsd()).isEqualByComparingTo("50800.00");
    }

    @Test
    void groupsByCountryInUsdWhenNoCountryFilter() {
        when(repository.findAllSalaryRows()).thenReturn(List.of(IN_ENG_1, IN_ENG_2, US_ENG, US_SALES));

        PayInsight insight = serviceWithFixture().payBy(GroupBy.COUNTRY, null);

        assertThat(insight.currency()).isEqualTo("USD");
        assertThat(group(insight, "IN").average()).isEqualByComparingTo("18000.00");
        assertThat(group(insight, "US").min()).isEqualByComparingTo("80000.00");
        assertThat(group(insight, "US").max()).isEqualByComparingTo("100000.00");
        assertThat(group(insight, "US").median()).isEqualByComparingTo("90000.00");
    }

    @Test
    void keepsLocalCurrencyWhenScopedToACountry() {
        when(repository.findSalaryRowsByCountry("IN")).thenReturn(List.of(IN_ENG_1, IN_ENG_2));

        PayInsight insight = serviceWithFixture().payBy(GroupBy.JOB_TITLE, "in");

        assertThat(insight.currency()).isEqualTo("INR");
        GroupStats engineers = group(insight, "Software Engineer");
        assertThat(engineers.headcount()).isEqualTo(2);
        assertThat(engineers.average()).isEqualByComparingTo("1500000.00");
    }

    @Test
    void sortsGroupsByAverageDescending() {
        when(repository.findAllSalaryRows()).thenReturn(List.of(IN_ENG_1, US_ENG, US_SALES));

        PayInsight insight = serviceWithFixture().payBy(GroupBy.DEPARTMENT, null);

        assertThat(insight.groups()).extracting(GroupStats::key).containsExactly("Sales", "Engineering");
    }

    @Test
    void rejectsUnknownCountryFilter() {
        assertThatThrownBy(() -> serviceWithFixture().payBy(GroupBy.COUNTRY, "ZZ"))
                .isInstanceOf(InvalidCountryException.class);
    }
}
