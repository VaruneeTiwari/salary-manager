package com.acme.salary.employee;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "employee")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(nullable = false)
    private String email;

    @Column(name = "job_title", nullable = false)
    private String jobTitle;

    @Column(nullable = false)
    private String department;

    @Column(nullable = false)
    private String country;

    @Column(nullable = false)
    private String currency;

    @Column(nullable = false)
    private BigDecimal salary;

    @Column(name = "hire_date", nullable = false)
    private LocalDate hireDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected Employee() {
        // required by JPA
    }

    public Employee(String fullName, String email, String jobTitle, String department,
                    Country country, BigDecimal salary, LocalDate hireDate) {
        applyDetails(fullName, email, jobTitle, department, country, salary, hireDate);
    }

    public void update(String fullName, String email, String jobTitle, String department,
                       Country country, BigDecimal salary, LocalDate hireDate) {
        applyDetails(fullName, email, jobTitle, department, country, salary, hireDate);
    }

    private void applyDetails(String fullName, String email, String jobTitle, String department,
                              Country country, BigDecimal salary, LocalDate hireDate) {
        this.fullName = fullName.trim();
        this.email = email.trim().toLowerCase(Locale.ROOT);
        this.jobTitle = jobTitle.trim();
        this.department = department.trim();
        this.country = country.name();
        this.currency = country.currency();          // currency always follows country
        this.salary = salary.setScale(2, RoundingMode.HALF_UP);
        this.hireDate = hireDate;
    }

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getJobTitle() { return jobTitle; }
    public String getDepartment() { return department; }
    public String getCountry() { return country; }
    public String getCurrency() { return currency; }
    public BigDecimal getSalary() { return salary; }
    public LocalDate getHireDate() { return hireDate; }
}
