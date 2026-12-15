package com.acme.salary.employee;

import java.util.Arrays;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Reference data for dropdowns in the UI. */
@RestController
public class MetadataController {

    public record CountryInfo(String code, String name, String currency) {
    }

    public record Metadata(List<CountryInfo> countries, List<String> departments, List<String> jobTitles) {
    }

    private final EmployeeRepository repository;

    public MetadataController(EmployeeRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/api/metadata")
    @Transactional(readOnly = true)
    public Metadata metadata() {
        List<CountryInfo> countries = Arrays.stream(Country.values())
                .map(c -> new CountryInfo(c.name(), c.displayName(), c.currency()))
                .toList();
        return new Metadata(countries, repository.findDistinctDepartments(), repository.findDistinctJobTitles());
    }
}
