package com.acme.salary.employee;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.acme.salary.fx.FxConverter;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository repository;

    private EmployeeService service;

    @BeforeEach
    void setUp() {
        service = new EmployeeService(repository, new FxConverter());
    }

    private static EmployeeRequest request(String email, String country, String salary) {
        return new EmployeeRequest("Asha Rao", email, "Software Engineer", "Engineering", country,
                new BigDecimal(salary), LocalDate.of(2022, 1, 15));
    }

    @Test
    void createDerivesCurrencyFromCountryAndReportsUsdValue() {
        when(repository.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        when(repository.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EmployeeResponse response = service.create(request("asha@acme.com", "IN", "1200000"));

        assertThat(response.currency()).isEqualTo("INR");
        assertThat(response.salaryUsd()).isEqualByComparingTo("14400.00");
    }

    @Test
    void createNormalisesEmailToLowerCase() {
        when(repository.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        when(repository.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EmployeeResponse response = service.create(request("  Asha@Acme.COM ", "US", "100000"));

        assertThat(response.email()).isEqualTo("asha@acme.com");
    }

    @Test
    void createRejectsDuplicateEmail() {
        when(repository.existsByEmailIgnoreCase(anyString())).thenReturn(true);

        assertThatThrownBy(() -> service.create(request("asha@acme.com", "IN", "1200000")))
                .isInstanceOf(DuplicateEmailException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void createRejectsUnknownCountry() {
        assertThatThrownBy(() -> service.create(request("asha@acme.com", "XX", "1000")))
                .isInstanceOf(InvalidCountryException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void updateChangesSalaryAndCurrencyWhenCountryChanges() {
        Employee existing = new Employee("Asha Rao", "asha@acme.com", "Software Engineer", "Engineering",
                Country.IN, new BigDecimal("1200000"), LocalDate.of(2022, 1, 15));
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.existsByEmailIgnoreCaseAndIdNot(anyString(), anyLong())).thenReturn(false);

        EmployeeResponse response = service.update(1L, request("asha@acme.com", "GB", "90000"));

        assertThat(response.currency()).isEqualTo("GBP");
        assertThat(response.salary()).isEqualByComparingTo("90000.00");
    }

    @Test
    void updateRejectsEmailUsedByAnotherEmployee() {
        Employee existing = new Employee("Asha Rao", "asha@acme.com", "Software Engineer", "Engineering",
                Country.IN, new BigDecimal("1200000"), LocalDate.of(2022, 1, 15));
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.existsByEmailIgnoreCaseAndIdNot(anyString(), anyLong())).thenReturn(true);

        assertThatThrownBy(() -> service.update(1L, request("taken@acme.com", "IN", "1200000")))
                .isInstanceOf(DuplicateEmailException.class);
    }

    @Test
    void updateOfMissingEmployeeFails() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(99L, request("a@acme.com", "IN", "1000")))
                .isInstanceOf(EmployeeNotFoundException.class);
    }

    @Test
    void deleteOfMissingEmployeeFails() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(99L)).isInstanceOf(EmployeeNotFoundException.class);
    }
}
