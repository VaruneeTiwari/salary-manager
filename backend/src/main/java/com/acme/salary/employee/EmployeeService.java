package com.acme.salary.employee;

import java.util.Set;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.acme.salary.common.PageResponse;
import com.acme.salary.fx.FxConverter;

@Service
public class EmployeeService {

    /** Whitelist of sortable properties: the API never exposes arbitrary entity paths. */
    private static final Set<String> SORTABLE = Set.of("fullName", "email", "jobTitle", "department", "country",
            "salary", "hireDate");

    private final EmployeeRepository repository;
    private final FxConverter fx;

    public EmployeeService(EmployeeRepository repository, FxConverter fx) {
        this.repository = repository;
        this.fx = fx;
    }

    @Transactional(readOnly = true)
    public PageResponse<EmployeeResponse> search(EmployeeFilter filter, Pageable pageable) {
        pageable.getSort().forEach(order -> {
            if (!SORTABLE.contains(order.getProperty())) {
                throw new InvalidSortException(order.getProperty());
            }
        });
        return PageResponse.of(repository.findAll(EmployeeSpecifications.from(filter), pageable).map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public EmployeeResponse get(Long id) {
        return toResponse(find(id));
    }

    @Transactional
    public EmployeeResponse create(EmployeeRequest request) {
        Country country = Country.fromCode(request.country());
        if (repository.existsByEmailIgnoreCase(request.email().trim())) {
            throw new DuplicateEmailException(request.email());
        }
        Employee employee = new Employee(request.fullName(), request.email(), request.jobTitle(),
                request.department(), country, request.salary(), request.hireDate());
        return toResponse(repository.save(employee));
    }

    @Transactional
    public EmployeeResponse update(Long id, EmployeeRequest request) {
        Employee employee = find(id);
        Country country = Country.fromCode(request.country());
        if (repository.existsByEmailIgnoreCaseAndIdNot(request.email().trim(), id)) {
            throw new DuplicateEmailException(request.email());
        }
        employee.update(request.fullName(), request.email(), request.jobTitle(),
                request.department(), country, request.salary(), request.hireDate());
        return toResponse(employee);   // dirty checking persists the change on commit
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(find(id));
    }

    private Employee find(Long id) {
        return repository.findById(id).orElseThrow(() -> new EmployeeNotFoundException(id));
    }

    private EmployeeResponse toResponse(Employee e) {
        return new EmployeeResponse(e.getId(), e.getFullName(), e.getEmail(), e.getJobTitle(), e.getDepartment(),
                e.getCountry(), e.getCurrency(), e.getSalary(), fx.toUsd(e.getSalary(), e.getCurrency()),
                e.getHireDate());
    }
}
