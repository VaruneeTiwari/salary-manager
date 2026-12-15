package com.acme.salary.seed;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.acme.salary.employee.Country;
import com.acme.salary.employee.Employee;
import com.acme.salary.fx.FxConverter;

/**
 * Generates realistic, deterministic employees: the same (count, seed, today) always yields the same data.
 * Pure class: no Spring, no database.
 */
public final class EmployeeGenerator {

    private record JobProfile(String title, String department, int baseUsd) {
    }

    private record CountryMix(Country country, int weightPercent, double payFactor) {
    }

    private static final List<JobProfile> JOBS = List.of(
            new JobProfile("Software Engineer", "Engineering", 110_000),
            new JobProfile("Senior Software Engineer", "Engineering", 145_000),
            new JobProfile("Engineering Manager", "Engineering", 175_000),
            new JobProfile("QA Engineer", "Engineering", 85_000),
            new JobProfile("DevOps Engineer", "Engineering", 120_000),
            new JobProfile("Data Scientist", "Data", 130_000),
            new JobProfile("Product Manager", "Product", 140_000),
            new JobProfile("Product Designer", "Product", 105_000),
            new JobProfile("Sales Executive", "Sales", 80_000),
            new JobProfile("Account Manager", "Sales", 95_000),
            new JobProfile("HR Specialist", "People", 70_000),
            new JobProfile("Recruiter", "People", 65_000),
            new JobProfile("Accountant", "Finance", 72_000),
            new JobProfile("Financial Analyst", "Finance", 88_000),
            new JobProfile("Operations Associate", "Operations", 55_000),
            new JobProfile("Support Specialist", "Operations", 50_000));

    /** Weights sum to 100. Pay factor is relative to US pay for the same role. */
    private static final List<CountryMix> COUNTRY_MIX = List.of(
            new CountryMix(Country.US, 25, 1.00),
            new CountryMix(Country.IN, 25, 0.28),
            new CountryMix(Country.GB, 10, 0.80),
            new CountryMix(Country.DE, 8, 0.85),
            new CountryMix(Country.CA, 7, 0.85),
            new CountryMix(Country.AU, 5, 0.90),
            new CountryMix(Country.SG, 5, 0.90),
            new CountryMix(Country.FR, 5, 0.80),
            new CountryMix(Country.JP, 5, 0.75),
            new CountryMix(Country.BR, 5, 0.40));

    private static final List<String> FIRST_NAMES = List.of(
            "Aarav", "Priya", "Liam", "Olivia", "Noah", "Emma", "Sofia", "Mateo", "Yuki", "Hiro",
            "Chen", "Mei", "Amara", "Kofi", "Lars", "Ingrid", "Rohan", "Ananya", "Lucas", "Chloe");

    private static final List<String> LAST_NAMES = List.of(
            "Sharma", "Patel", "Smith", "Johnson", "Brown", "Garcia", "Martin", "Muller", "Tanaka", "Sato",
            "Wang", "Lee", "Okafor", "Mensah", "Nilsson", "Silva", "Singh", "Kapoor", "Dubois", "Wilson");

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final FxConverter fx;

    public EmployeeGenerator(FxConverter fx) {
        this.fx = fx;
    }

    public List<Employee> generate(int count, long seed, LocalDate today) {
        Random random = new Random(seed);
        List<Employee> employees = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            String first = FIRST_NAMES.get(random.nextInt(FIRST_NAMES.size()));
            String last = LAST_NAMES.get(random.nextInt(LAST_NAMES.size()));
            JobProfile job = JOBS.get(random.nextInt(JOBS.size()));
            CountryMix mix = pickCountry(random);
            LocalDate hireDate = today.minusDays(random.nextInt(3_650));

            employees.add(new Employee(
                    first + " " + last,
                    "%s.%s.%d@acme.com".formatted(first.toLowerCase(), last.toLowerCase(), i + 1),
                    job.title(),
                    job.department(),
                    mix.country(),
                    localSalary(job, mix, random),
                    hireDate));
        }
        return employees;
    }

    private BigDecimal localSalary(JobProfile job, CountryMix mix, Random random) {
        double variation = 0.85 + random.nextDouble() * 0.30;           // +/- 15 percent around the base
        BigDecimal usd = BigDecimal.valueOf(job.baseUsd() * mix.payFactor() * variation);
        BigDecimal local = fx.fromUsd(usd, mix.country().currency());
        return local.divide(HUNDRED, 0, RoundingMode.HALF_UP).multiply(HUNDRED);   // round to nearest 100
    }

    private static CountryMix pickCountry(Random random) {
        int roll = random.nextInt(100);
        int cumulative = 0;
        for (CountryMix mix : COUNTRY_MIX) {
            cumulative += mix.weightPercent();
            if (roll < cumulative) {
                return mix;
            }
        }
        return COUNTRY_MIX.get(COUNTRY_MIX.size() - 1);
    }
}
