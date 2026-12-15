package com.acme.salary.employee;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeResponse(
        Long id,
        String fullName,
        String email,
        String jobTitle,
        String department,
        String country,
        String currency,
        BigDecimal salary,
        BigDecimal salaryUsd,
        LocalDate hireDate) {
}
