package com.acme.salary.insights;

public enum GroupBy {
    COUNTRY, DEPARTMENT, JOB_TITLE;

    String keyOf(SalaryRow row) {
        return switch (this) {
            case COUNTRY -> row.country();
            case DEPARTMENT -> row.department();
            case JOB_TITLE -> row.jobTitle();
        };
    }
}
