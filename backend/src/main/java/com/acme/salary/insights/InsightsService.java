package com.acme.salary.insights;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.acme.salary.employee.Country;
import com.acme.salary.fx.FxConverter;

@Service
@Transactional(readOnly = true)
public class InsightsService {

    private static final String REPORTING_CURRENCY = "USD";

    private final SalaryReadRepository repository;
    private final FxConverter fx;

    public InsightsService(SalaryReadRepository repository, FxConverter fx) {
        this.repository = repository;
        this.fx = fx;
    }

    public OrgSummary summary() {
        List<SalaryRow> rows = repository.findAllSalaryRows();
        List<BigDecimal> usdAmounts = rows.stream().map(this::inUsd).toList();
        SalaryStatistics stats = SalaryStatistics.of(usdAmounts);
        BigDecimal total = usdAmounts.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        long countries = rows.stream().map(SalaryRow::country).distinct().count();
        return new OrgSummary(stats.count(), countries, total, stats.average(), stats.median());
    }

    /**
     * Pay statistics per group. Without a country filter amounts are normalised to USD so countries are
     * comparable; with a country filter they stay in that country's local currency (no FX distortion).
     */
    public PayInsight payBy(GroupBy groupBy, String countryCode) {
        boolean scoped = StringUtils.hasText(countryCode);
        Country country = scoped ? Country.fromCode(countryCode) : null;

        List<SalaryRow> rows = scoped
                ? repository.findSalaryRowsByCountry(country.name())
                : repository.findAllSalaryRows();
        Function<SalaryRow, BigDecimal> amount = scoped ? SalaryRow::salary : this::inUsd;

        Map<String, List<BigDecimal>> amountsByGroup = rows.stream().collect(
                Collectors.groupingBy(groupBy::keyOf, Collectors.mapping(amount, Collectors.toList())));

        List<GroupStats> groups = amountsByGroup.entrySet().stream()
                .map(entry -> toGroupStats(entry.getKey(), SalaryStatistics.of(entry.getValue())))
                .sorted(Comparator.comparing(GroupStats::average).reversed())
                .toList();

        return new PayInsight(scoped ? country.currency() : REPORTING_CURRENCY, groupBy, groups);
    }

    private BigDecimal inUsd(SalaryRow row) {
        return fx.toUsd(row.salary(), row.currency());
    }

    private static GroupStats toGroupStats(String key, SalaryStatistics s) {
        return new GroupStats(key, s.count(), s.min(), s.max(), s.average(), s.median());
    }
}
