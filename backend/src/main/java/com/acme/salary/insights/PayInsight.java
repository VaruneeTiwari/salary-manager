package com.acme.salary.insights;

import java.util.List;

/** Group statistics, all expressed in {@code currency}. */
public record PayInsight(String currency, GroupBy groupBy, List<GroupStats> groups) {
}
