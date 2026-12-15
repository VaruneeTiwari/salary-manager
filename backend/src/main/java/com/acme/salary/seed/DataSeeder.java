package com.acme.salary.seed;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.acme.salary.employee.Employee;
import com.acme.salary.fx.FxConverter;

/**
 * Seeds the database on startup when it is empty. Idempotent: a restart never duplicates data.
 * Uses JDBC batches rather than JPA saveAll because 10,000 managed entities are pure overhead here.
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private static final long SEED = 42L;
    private static final int BATCH_SIZE = 1_000;
    private static final String INSERT = """
            INSERT INTO employee (full_name, email, job_title, department, country, currency, salary,
                                  hire_date, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private final JdbcTemplate jdbc;
    private final FxConverter fx;
    private final int count;

    public DataSeeder(JdbcTemplate jdbc, FxConverter fx, @Value("${app.seed.count:10000}") int count) {
        this.jdbc = jdbc;
        this.fx = fx;
        this.count = count;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Long existing = jdbc.queryForObject("SELECT COUNT(*) FROM employee", Long.class);
        if (existing != null && existing > 0) {
            log.info("Seeding skipped: {} employees already present", existing);
            return;
        }
        long started = System.currentTimeMillis();
        List<Employee> employees = new EmployeeGenerator(fx).generate(count, SEED, LocalDate.now());
        Timestamp now = Timestamp.valueOf(LocalDateTime.now());

        for (int from = 0; from < employees.size(); from += BATCH_SIZE) {
            List<Object[]> batch = new ArrayList<>(BATCH_SIZE);
            for (Employee e : employees.subList(from, Math.min(from + BATCH_SIZE, employees.size()))) {
                batch.add(new Object[] {e.getFullName(), e.getEmail(), e.getJobTitle(), e.getDepartment(),
                        e.getCountry(), e.getCurrency(), e.getSalary(), Date.valueOf(e.getHireDate()), now, now});
            }
            jdbc.batchUpdate(INSERT, batch);
        }
        log.info("Seeded {} employees in {} ms", employees.size(), System.currentTimeMillis() - started);
    }
}
