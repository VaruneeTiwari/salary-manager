package com.acme.salary.seed;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.acme.salary.employee.Country;
import com.acme.salary.employee.Employee;
import com.acme.salary.fx.FxConverter;

class EmployeeGeneratorTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 1, 1);
    private final EmployeeGenerator generator = new EmployeeGenerator(new FxConverter());

    @Test
    void generatesTheRequestedNumberOfEmployees() {
        assertThat(generator.generate(10_000, 42, TODAY)).hasSize(10_000);
    }

    @Test
    void sameSeedProducesIdenticalData() {
        List<Employee> first = generator.generate(200, 7, TODAY);
        List<Employee> second = generator.generate(200, 7, TODAY);

        for (int i = 0; i < first.size(); i++) {
            assertThat(second.get(i).getEmail()).isEqualTo(first.get(i).getEmail());
            assertThat(second.get(i).getSalary()).isEqualByComparingTo(first.get(i).getSalary());
            assertThat(second.get(i).getCountry()).isEqualTo(first.get(i).getCountry());
        }
    }

    @Test
    void emailsAreUnique() {
        List<Employee> employees = generator.generate(10_000, 42, TODAY);

        assertThat(new HashSet<>(employees.stream().map(Employee::getEmail).toList())).hasSize(10_000);
    }

    @Test
    void everyEmployeeHasAValidCountryMatchingCurrencyAndPositiveSalary() {
        for (Employee e : generator.generate(2_000, 42, TODAY)) {
            assertThat(e.getCurrency()).isEqualTo(Country.valueOf(e.getCountry()).currency());
            assertThat(e.getSalary()).isGreaterThan(BigDecimal.ZERO);
            assertThat(e.getHireDate()).isBeforeOrEqualTo(TODAY);
        }
    }

    @Test
    void coversAllConfiguredCountries() {
        long distinctCountries = generator.generate(2_000, 42, TODAY).stream()
                .map(Employee::getCountry).distinct().count();

        assertThat(distinctCountries).isEqualTo(Country.values().length);
    }
}
