export interface Employee {
  id: number;
  fullName: string;
  email: string;
  jobTitle: string;
  department: string;
  country: string;
  currency: string;
  salary: number;
  salaryUsd: number;
  hireDate: string;
}

export interface EmployeeRequest {
  fullName: string;
  email: string;
  jobTitle: string;
  department: string;
  country: string;
  salary: number;
  hireDate: string;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface CountryInfo {
  code: string;
  name: string;
  currency: string;
}

export interface Metadata {
  countries: CountryInfo[];
  departments: string[];
  jobTitles: string[];
}

export interface EmployeeQuery {
  search?: string;
  country?: string;
  department?: string;
  jobTitle?: string;
  page: number;
  size: number;
  sort: string;
}

export type GroupBy = 'COUNTRY' | 'DEPARTMENT' | 'JOB_TITLE';

export interface OrgSummary {
  headcount: number;
  countries: number;
  totalPayrollUsd: number;
  averageSalaryUsd: number;
  medianSalaryUsd: number;
}

export interface GroupStats {
  key: string;
  headcount: number;
  min: number;
  max: number;
  average: number;
  median: number;
}

export interface PayInsight {
  currency: string;
  groupBy: GroupBy;
  groups: GroupStats[];
}
