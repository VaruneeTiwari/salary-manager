package com.acme.salary.employee;

/** Optional filters for the employee directory. Null or blank means "no filter". */
public record EmployeeFilter(String search, String country, String department, String jobTitle) {
}
