package com.acme.salary.insights;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import com.acme.salary.employee.Employee;

/** Read-only repository: analytics never loads full entities. */
public interface SalaryReadRepository extends Repository<Employee, Long> {

    @Query("select new com.acme.salary.insights.SalaryRow(e.country, e.department, e.jobTitle, e.currency, e.salary) "
            + "from Employee e")
    List<SalaryRow> findAllSalaryRows();

    @Query("select new com.acme.salary.insights.SalaryRow(e.country, e.department, e.jobTitle, e.currency, e.salary) "
            + "from Employee e where e.country = :country")
    List<SalaryRow> findSalaryRowsByCountry(String country);
}
