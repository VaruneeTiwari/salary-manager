package com.acme.salary.seed;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.acme.salary.employee.EmployeeRepository;
import com.acme.salary.insights.GroupBy;
import com.acme.salary.insights.InsightsService;

@SpringBootTest(properties = {
        "app.seed.enabled=true",
        "app.seed.count=1000",
        "spring.datasource.url=jdbc:h2:mem:seed_test;MODE=MySQL"})
class DataSeederIntegrationTest {

    @Autowired
    private EmployeeRepository repository;

    @Autowired
    private InsightsService insights;

    @Test
    void seedsConfiguredNumberOfEmployees() {
        assertThat(repository.count()).isEqualTo(1000);
    }

    @Test
    void seededDataSupportsInsights() {
        assertThat(insights.summary().headcount()).isEqualTo(1000);
        assertThat(insights.payBy(GroupBy.COUNTRY, null).groups()).hasSize(10);
    }
}
