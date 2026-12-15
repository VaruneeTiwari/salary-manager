package com.acme.salary.employee;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import jakarta.persistence.criteria.Predicate;

final class EmployeeSpecifications {

    private EmployeeSpecifications() {
    }

    static Specification<Employee> from(EmployeeFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(filter.search())) {
                String pattern = "%" + filter.search().trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("fullName")), pattern),
                        cb.like(cb.lower(root.get("email")), pattern)));
            }
            if (StringUtils.hasText(filter.country())) {
                predicates.add(cb.equal(root.get("country"), filter.country().trim().toUpperCase(Locale.ROOT)));
            }
            if (StringUtils.hasText(filter.department())) {
                predicates.add(cb.equal(root.get("department"), filter.department()));
            }
            if (StringUtils.hasText(filter.jobTitle())) {
                predicates.add(cb.equal(root.get("jobTitle"), filter.jobTitle()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
